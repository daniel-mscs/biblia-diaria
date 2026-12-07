package com.biblia.diaria;

import android.content.Context;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Random;

/**
 * Versículo do dia: sorteado de forma "aleatória" mas fixa para cada data,
 * assim o app e o widget mostram o mesmo versículo o dia inteiro.
 * Formato de cada linha de assets/daily.txt: livro|capítulo|versículo|referência|texto
 */
final class Verses {
    private static List<String> pool;

    private Verses() {}

    static synchronized List<String> pool(Context ctx) {
        if (pool != null) return pool;
        List<String> list = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                ctx.getAssets().open("daily.txt"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) if (!line.isEmpty()) list.add(line);
        } catch (Exception e) {
            list.add("18|23|1|Salmos 23:1|O SENHOR é meu pastor; nada me faltará.");
        }
        pool = list;
        return pool;
    }

    static String today(Context ctx) {
        Calendar c = Calendar.getInstance();
        long x = c.get(Calendar.YEAR) * 10000L + (c.get(Calendar.MONTH) + 1) * 100L + c.get(Calendar.DAY_OF_MONTH);
        for (int i = 0; i < 3; i++) x = (x * 48271L) % 2147483647L;
        List<String> p = pool(ctx);
        return p.get((int) (x % p.size()));
    }

    static String random(Context ctx) {
        List<String> p = pool(ctx);
        return p.get(new Random().nextInt(p.size()));
    }

    /** [0]=livro, [1]=capítulo, [2]=versículo, [3]=referência, [4]=texto */
    static String[] split(String line) {
        return line.split("\\|", 5);
    }
}
