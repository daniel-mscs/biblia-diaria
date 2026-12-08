<div align="center">

<img src="docs/icone.png" width="128" alt="Ícone da Bíblia Diária">

# Bíblia Diária

**Um versículo novo todo dia, direto na tela inicial do seu celular.**

Leia a Bíblia inteira, abra uma página aleatória e deixe que a Palavra te encontre.

![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)
![Offline](https://img.shields.io/badge/funciona-offline-b5652b)
![Tamanho](https://img.shields.io/badge/APK-1.4%20MB-8a7f74)
![Tradução](https://img.shields.io/badge/texto-B%C3%ADblia%20Livre-f3e4d6)

[**⬇️ Baixar o APK**](release/BibliaDiaria.apk)

</div>

---

## 📱 Telas

<p align="center">
  <img src="docs/hoje.png" width="200" alt="Versículo do dia">
  &nbsp;
  <img src="docs/leitura.png" width="200" alt="Leitura de capítulo">
  &nbsp;
  <img src="docs/livros.png" width="200" alt="Lista de livros">
  &nbsp;
  <img src="docs/escuro.png" width="200" alt="Tema escuro">
  &nbsp;
  <img src="docs/explicacao.png" width="200" alt="Explicação do versículo">
</p>

<p align="center">
  <img src="docs/widget.png" width="400" alt="Widget claro">
  &nbsp;
  <img src="docs/widget-escuro.png" width="400" alt="Widget escuro">
  <br><sub>Widget da tela inicial, claro e escuro (ilustração)</sub>
</p>

## ✨ Recursos

| | |
|---|---|
| ☀️ **Versículo do dia** | Um versículo de encorajamento sorteado para cada data. Troca à meia-noite e é o mesmo no app e no widget. |
| 🧩 **Widget** | Mostra o versículo do dia na tela inicial. Toque para abrir o capítulo; **🎲 outro** sorteia um novo na hora. |
| 📖 **Bíblia completa** | 66 livros e 31.102 versículos, com busca de livro, navegação entre capítulos e *Continuar lendo*. |
| 🎲 **Página aleatória** | Abre um capítulo surpresa, sorteado entre todos os 1.189 capítulos. |
| 💡 **Explicar versículo** | Toque em qualquer versículo → *Explicar*. Abre a pergunta pronta no **ChatGPT**, no Claude ou em outro app, já com o trecho ao redor. Com uma chave da API (opcional), a explicação aparece dentro do app: em palavras de hoje, contexto, por que foi dito, significado e aplicação, e dá pra fazer perguntas. |
| ↗️ **Compartilhar** | Envie o versículo pelo WhatsApp, Instagram ou qualquer app. |
| 🌙 **Modo escuro** | Segue o modo escuro do celular automaticamente (app **e** widget), ou troque na hora pelo botão 🌙. |
| 🌗 **Temas** | Automático, claro, sépia e escuro, com tamanho de letra ajustável. |
| ✈️ **Offline** | Todo o texto vem dentro do app. Sem internet, sem anúncios, sem cadastro. |

## 📥 Instalação

1. Baixe o [**BibliaDiaria.apk**](release/BibliaDiaria.apk) no celular.
2. Abra o arquivo e, se o Android pedir, permita **instalar apps de fontes desconhecidas**.
3. Para o widget: segure o dedo na tela inicial → **Widgets** → **Bíblia Diária** → arraste para a tela.

## 🛠️ Como funciona

```
app/src/main/
├── assets/
│   ├── index.html      → interface (HTML + CSS + JS) exibida num WebView
│   ├── bible.js        → a Bíblia completa (gerada)
│   └── daily.txt       → versículos candidatos ao "versículo do dia" (gerado)
├── java/com/biblia/diaria/
│   ├── MainActivity.java → abre a interface e faz a ponte JS ↔ Android
│   ├── VerseWidget.java  → widget da tela inicial + troca à meia-noite
│   ├── Explainer.java    → explicação do versículo pela API do Claude (opcional)
│   └── Verses.java       → sorteio do versículo do dia (fixo por data)
└── res/                  → layout do widget, ícones, cores
tools/
├── prepare_data.py     → limpa o texto e gera bible.js / daily.txt
└── make_icon.py        → desenha o ícone em todas as densidades
```

**Versículo do dia:** a data (`AAAAMMDD`) alimenta um gerador pseudoaleatório que escolhe uma linha de `daily.txt`. Assim o dia inteiro mostra o mesmo versículo, sem precisar de internet nem de servidor.

**Seleção dos versículos:** `prepare_data.py` separa versículos de Salmos, Provérbios, Isaías, Evangelhos e Cartas que tenham tamanho bom para ler de relance e palavras de encorajamento (*amor, paz, graça, esperança…*), descartando trechos de juízo e guerra.

## 🔨 Compilar

Não precisa de Android Studio. Com `aapt`, `dalvik-exchange`, `zipalign`, `apksigner` e um JDK instalados:

```bash
sudo apt install aapt dalvik-exchange zipalign apksigner openjdk-17-jdk
```

```bash
ANDROID_JAR=/caminho/para/android-33/android.jar ./build.sh
```

O APK sai em `release/BibliaDiaria.apk`. Na primeira vez é criado um `release.keystore` (que **não** vai para o Git). Guarde-o: atualizações do app precisam ser assinadas com a mesma chave. Use `KS_PASS` para definir sua própria senha.

Para regenerar os dados da Bíblia a partir dos JSON da Bíblia Livre:

```bash
python3 tools/prepare_data.py /caminho/BLIVRE app/src/main/assets
```

## 📜 Texto bíblico

O texto é a **[Bíblia Livre](https://github.com/blivre/BibliaLivre)** (BLIVRE), tradução em português de uso livre, obtida em formato JSON pelo projeto [damarals/biblias](https://github.com/damarals/biblias). Foram feitas apenas correções de espaçamento e pontuação.

<div align="center">
<br>

*“Tua palavra é lâmpada para meus pés e luz para meu caminho.”*
<br><sub>Salmos 119:105</sub>

</div>
