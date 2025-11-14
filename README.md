# DisegnoGeometrico2D: Progetto di Software Architecture Design (Gruppo 12)

[![JavaFX](https://img.shields.io/badge/UI-JavaFX-orange.svg)](https://openjfx.io/)
[![Java](https://img.shields.io/badge/Java-11%2B-blue.svg)](https://www.java.com)
[![Maven](https://img.shields.io/badge/Build-Maven-red.svg)](https://maven.apache.org/)
[![Trello](https://img.shields.io/badge/Trello-Board-blue.svg)](https://trello.com/b/uZjJvrpM/group-12-software-architecture-design-project)

Applicazione desktop interattiva per il disegno geometrico 2D, sviluppata in Java con metodologia Scrum per il corso di _Software Architecture Design_ presso l'Università degli Studi di Salerno.

---

## 📐 Descrizione del progetto

Questo progetto è un'applicazione grafica che consente agli utenti di creare, visualizzare, modificare e gestire forme geometriche (come linee, rettangoli, cerchi, ecc.) su una tela (canvas) interattiva.

L'architettura del software è progettata per essere robusta e scalabile, seguendo i principi di sviluppo della Software Engineering. La gestione del progetto è stata condotta utilizzando la metodologia agile **Scrum**, con sprint e attività tracciate sulla nostra Trello Board.

### Esempio di utilizzo
![Usage example](./img/drawing.png)

---

## ✨ Funzionalità (Features)

* **Creazione di Forme:** Disegno di figure base (linee, rettangoli, cerchi, poligoni,testo, ecc.) tramite input del mouse.
* **Manipolazione:** Selezione, spostamento, ridimensionamento e rotazione delle forme sulla tela.
* **Modifica Attributi:** Possibilità di cambiare colore (bordo e riempimento), spessore della linea e altri stili.
* **Gestione Oggetti e file:** Funzionalità di "Annulla" (Undo) e salvataggio e caricamento dei disegni in un formato personalizzato (JSON).

---

## 🛠️ Tecnologie utilizzate

* **Linguaggio Core:** **Java 11** 
* **Interfaccia Grafica (GUI):** **JavaFX** (gestita tramite file FXML e definita mediante SceneBuilder)
* **Build & Dependency Management:** **Apache Maven**
* **Testing:** **JUnit 5** per i test unitari e di integrazione.
* **Metodologia Agile:** **Scrum** (gestito tramite Trello)

---

## 🏗️ Struttura del progetto

Il progetto segue la struttura standard di Maven per separare il codice sorgente, le risorse e i test.

```bash
├── src/
│   ├── main/
│   │   ├── java/         # Codice sorgente Java dell'applicazione
│   │   └── resources/    # Risorse (file FXML, CSS, immagini)
│   └── test/
│       ├── java/         # Codice dei test (JUnit)
│       └── resources/    # Risorse per i test
├── .gitignore            # File per ignorare file di build e IDE
├── pom.xml               # Il file di configurazione di Maven
└── README.md             # Questo file
