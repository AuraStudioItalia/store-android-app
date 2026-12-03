<div align="center">

<img src="assets/aurastorebanner.png" alt="Banner di Aura Store" width="100%">

# Aura Store per Android

**Installa e gestisci tutte le app Aura da un unico posto.**

![Piattaforma](https://img.shields.io/badge/Piattaforma-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![IDE](https://img.shields.io/badge/IDE-Android%20Studio-4285F4?style=for-the-badge&logo=androidstudio&logoColor=white)
![JDK](https://img.shields.io/badge/JDK-17%2B-F89820?style=for-the-badge&logo=openjdk&logoColor=white)
![Licenza](https://img.shields.io/badge/Licenza-AGPL-A42E2B?style=for-the-badge&logo=gnu&logoColor=white)

[Funzionalità](#-funzionalità) • [Requisiti](#-requisiti-di-sistema) • [Compilazione](#-compilazione) • [Struttura](#-struttura-del-progetto) • [Sicurezza](#-sicurezza) • [Licenza](#-licenza)

</div>

---

Benvenuto nel repository ufficiale di **Aura Store**, lo store digitale progettato per semplificare l'installazione e la gestione delle app Android di Aura.

## ✨ Funzionalità

| Funzionalità | Descrizione |
| :--- | :--- |
| 📦 **Installazione** | Installa le app Aura direttamente dallo store |
| 🧩 **Gestione** | Gestisci le app Aura da un'unica interfaccia |
| 🌐 **Repository esterni** | Aggiungi altre sorgenti che seguono lo schema Aura Store |

## 📋 Requisiti di sistema

| Strumento | Versione |
| :--- | :--- |
| **Android Studio** | Jellyfish o superiore (consigliata) |
| **Java Development Kit (JDK)** | 17 o superiore |
| **Android SDK** | API Level 34 o superiore |
| **Gradle** | 8.0 o superiore |

> [!TIP]
> Usa il Gradle Wrapper incluso nel progetto (`gradlew`): garantisce build coerenti senza installare Gradle manualmente.

## 🚀 Compilazione

### 1. Clona il repository

```bash
git clone https://github.com/AuraStudioItalia/store-android-app.git
cd store-android-app
```

### 2. Apri il progetto

1. Avvia **Android Studio**.
2. Seleziona **File > Open** e scegli la cartella `store-android-app`.
3. Attendi il completamento della sincronizzazione di Gradle.

### 3. Compila l'app

Da Android Studio, seleziona **Build > Make Project**.

In alternativa, genera l'APK di debug dal terminale.

**Linux e macOS**

```bash
./gradlew assembleDebug
```

**Windows (PowerShell)**

```powershell
.\gradlew.bat assembleDebug
```

L'APK viene generato normalmente in `app/build/outputs/apk/debug/`.

### 4. Avvia l'app

1. Collega un dispositivo Android con il **Debug USB** abilitato, oppure avvia un emulatore.
2. Premi il pulsante **Run** ▶️ in Android Studio.

> [!NOTE]
> L'APK di debug è destinato esclusivamente a sviluppo e test. Per la distribuzione usa una build di release firmata.

## 📁 Struttura del progetto

```text
store-android-app/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── res/
│   └── build.gradle
└── assets/
    └── aurastorebanner.png
```

| Percorso | Contenuto |
| :--- | :--- |
| `app/src/main/java` | Codice sorgente Kotlin/Java |
| `app/src/main/res` | Layout XML, immagini e icone |
| `app/build.gradle` | Dipendenze e configurazione della build |
| `assets` | Risorse grafiche del repository |

## 🔒 Sicurezza

> [!WARNING]
> Aggiungi solo repository esterni di cui ti fidi. Il rispetto dello schema Aura Store non garantisce che le app distribuite siano sicure.

- Verifica la provenienza di un repository prima di aggiungerlo.
- Controlla i permessi richiesti dalle app installate.
- Non includere nel codice chiavi di firma, password o token.
- Segnala le vulnerabilità in privato ai maintainer, evitando di pubblicarne i dettagli nelle issue.

## 🤝 Contribuire

I contributi sono benvenuti.

1. Esegui il fork del repository.
2. Crea un branch dedicato:
   ```bash
   git checkout -b feature/nome-funzionalita
   ```
3. Verifica che il progetto compili correttamente.
4. Registra le modifiche con un commit chiaro.
5. Pubblica il branch e apri una **Pull Request**.

## 📄 Licenza

Questo progetto è rilasciato sotto licenza **AGPL**. Consulta il file [`LICENSE`](LICENSE) per i dettagli.

---

<div align="center">

**Realizzato da [Aura Studio Italia](https://github.com/AuraStudioItalia)**

⭐ Se il progetto ti piace, lascia una stella al repository.

</div>