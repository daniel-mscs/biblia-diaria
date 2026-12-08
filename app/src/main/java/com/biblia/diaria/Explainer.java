package com.biblia.diaria;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Pede ao Claude a explicação de um versículo (API de Mensagens da Anthropic).
 * Chamada HTTP direta: o build deste app não usa Gradle, então não dá para incluir o SDK Java.
 */
final class Explainer {
    private static final String URL_API = "https://api.anthropic.com/v1/messages";
    static final String MODEL = "claude-opus-5-5";

    static final String SYSTEM =
        "Você é um professor de Bíblia gentil e paciente, dentro de um app de leitura bíblica. "
      + "A pessoa leu um versículo e não entendeu bem. Explique em português do Brasil atual, simples e acolhedor, "
      + "como quem conversa, sem termos técnicos (ou explicando-os quando aparecerem). "
      + "O texto bíblico do app é a Bíblia Livre, que tem linguagem um pouco antiga.\n\n"
      + "Na primeira explicação use exatamente estas seções, com títulos começando por '## ':\n"
      + "## Em palavras de hoje\n(o versículo reescrito em linguagem atual, 1 a 3 frases)\n"
      + "## O contexto\n(quem fala, para quem, quando e o que estava acontecendo)\n"
      + "## Por que foi dito\n(a razão, o problema ou a pergunta por trás do texto; explique costumes da época se ajudar)\n"
      + "## O que significa\n(a ideia central, e outros trechos da Bíblia que ajudam a entender, citando a referência)\n"
      + "## Para a vida hoje\n(uma aplicação prática curta)\n\n"
      + "Seja fiel ao texto e ao contexto. Quando cristãos interpretam um trecho de formas diferentes, diga isso com respeito, "
      + "sem tomar partido de uma denominação. Não invente fatos históricos; se algo for incerto, diga que é incerto. "
      + "Total de cerca de 250 a 350 palavras. Use **negrito** só em poucas palavras-chave. Não use tabelas.\n"
      + "Nas perguntas seguintes, responda direto à dúvida, em poucos parágrafos, sem repetir as seções.";

    private Explainer() {}

    /**
     * @param apiKey   chave da API da Anthropic
     * @param messages histórico da conversa (JSON) já com a última pergunta do usuário
     * @return {"ok":true,"text":"...","content":[...]} ou {"ok":false,"error":"..."}
     */
    static JSONObject ask(String apiKey, JSONArray messages) {
        JSONObject out = new JSONObject();
        try {
            JSONObject body = new JSONObject();
            body.put("model", MODEL);
            body.put("max_tokens", 8000);
            body.put("system", SYSTEM);
            body.put("messages", messages);
            body.put("output_config", new JSONObject().put("effort", "low"));
            body.put("fallbacks", "default"); // se o modelo recusar, a própria API tenta outro modelo

            HttpURLConnection c = (HttpURLConnection) new URL(URL_API).openConnection();
            c.setRequestMethod("POST");
            c.setConnectTimeout(20000);
            c.setReadTimeout(120000);
            c.setDoOutput(true);
            c.setRequestProperty("content-type", "application/json");
            c.setRequestProperty("x-api-key", apiKey);
            c.setRequestProperty("anthropic-version", "2026-10-21");
            c.setRequestProperty("anthropic-beta", "server-side-fallback-2026-07-01");
            try (OutputStream os = c.getOutputStream()) {
                os.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }

            int status = c.getResponseCode();
            String raw = read(status >= 400 ? c.getErrorStream() : c.getInputStream());
            if (status != 200) return out.put("ok", false).put("error", friendlyError(status, raw));

            JSONObject res = new JSONObject(raw);
            if ("refusal".equals(res.optString("stop_reason"))) {
                return out.put("ok", false).put("error", "O Claude não conseguiu responder essa pergunta. Tente perguntar de outro jeito.");
            }
            JSONArray content = res.getJSONArray("content");
            StringBuilder text = new StringBuilder();
            for (int i = 0; i < content.length(); i++) {
                JSONObject block = content.getJSONObject(i);
                if ("text".equals(block.optString("type"))) text.append(block.optString("text"));
            }
            if (text.length() == 0) return out.put("ok", false).put("error", "A resposta veio vazia. Tente de novo.");
            // "content" completo volta para o JS: nas perguntas seguintes ele é reenviado sem alterações
            return out.put("ok", true).put("text", text.toString()).put("content", content);
        } catch (java.net.UnknownHostException | java.net.SocketTimeoutException | java.net.ConnectException e) {
            return safe(out, "Sem conexão com a internet. As explicações precisam de internet.");
        } catch (Exception e) {
            return safe(out, "Não foi possível obter a explicação (" + e.getClass().getSimpleName() + ").");
        }
    }

    private static String friendlyError(int status, String raw) {
        switch (status) {
            case 401: return "A chave da API não é válida. Confira em Ajustes.";
            case 403: return "Essa chave não tem permissão para usar o Claude.";
            case 402: case 400:
                if (raw != null && raw.toLowerCase().contains("credit"))
                    return "Sua conta da API está sem créditos. Adicione créditos no Console da Anthropic.";
                return "Pedido recusado pela API (erro " + status + ").";
            case 429: return "Muitos pedidos seguidos. Espere um minuto e tente de novo.";
            case 529: case 503: case 500: return "O serviço do Claude está ocupado agora. Tente de novo em instantes.";
            default: return "Erro " + status + " ao falar com o Claude.";
        }
    }

    private static JSONObject safe(JSONObject o, String msg) {
        try { return o.put("ok", false).put("error", msg); } catch (Exception e) { return o; }
    }

    private static String read(InputStream in) throws java.io.IOException {
        if (in == null) return "";
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) b.write(buf, 0, n);
        in.close();
        return new String(b.toByteArray(), StandardCharsets.UTF_8);
    }
}
