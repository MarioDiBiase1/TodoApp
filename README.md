TodoApp – README
1️⃣ Descrizione del progetto

TodoApp è un’applicazione Android per la gestione di task personali, sviluppata in Kotlin con Android Studio.
L’app consente di creare, modificare, eliminare e filtrare task, con gestione di:

Priorità dei task (High, Medium, Low)

Categoria del task (Work, Personal, Study, Other)

Data di creazione e data di scadenza

Stato completato/non completato

Ordinamento dei task per data di creazione, priorità o scadenza

L’interfaccia è realizzata con Jetpack Compose, mentre la logica di business utilizza MVVM con ViewModel e StateFlow.

2️⃣ Tecnologie utilizzate

Linguaggio: Kotlin

IDE: Android Studio

UI: Jetpack Compose

Database locale: Room (TaskEntity, TaskDao, AppDatabase)

Dependency Injection: Hilt

Gestione stato e reattività: StateFlow / Flow

Architettura: MVVM (Model–View–ViewModel)

Altre librerie:

Material Components (com.google.android.material:material)

Navigation Compose (androidx.navigation:navigation-compose)

Coroutines (kotlinx.coroutines)

3️⃣ Architettura e pattern utilizzati

L’app segue il pattern MVVM:

Model: TaskEntity, TaskRepository

View: Composable functions (TaskListScreen, TaskItem, AddEditTaskScreen)

ViewModel: TaskViewModel, gestisce filtri, ordinamento, aggiunta/modifica/eliminazione task

Note sull’architettura:

TaskViewModel espone StateFlow dei task filtrati e ordinati in base a criteri scelti dall’utente.

La UI si aggiorna automaticamente quando i dati cambiano grazie a Flow + Compose.

Hilt è usato per l’iniezione delle dipendenze di repository e database.

4️⃣ Funzionalità principali

Gestione task

Creazione, modifica e cancellazione task

Checkbox per marcare task completati

Filtri e ricerca

Filtraggio task completati / non completati / tutti

Ricerca per titolo

Ordinamento

Ordinamento per:

Data di creazione (CREATED_AT)

Priorità (PRIORITY)

Data di scadenza (DUE_DATE)

L’utente può cambiare l’ordinamento tramite pulsante in alto a destra

Visualizzazione chiara

Task mostrano: titolo, descrizione, categoria, priorità, data creazione, data scadenza

Data di scadenza evidenziata in rosso se scaduta

5️⃣ Esempio di codice

TaskViewModel – gestione ordinamento e filtri:

val filtered: StateFlow<List<TaskEntity>> = combine(
    tasksFlow, _uiQuery, _filterDone, _sortType
) { tasks, query, filterDone, sort ->
    var list = tasks.filter { t ->
        val matchesQuery = query.isBlank() || t.title.contains(query, ignoreCase = true)
        val matchesDone = filterDone == null || t.isDone == filterDone
        matchesQuery && matchesDone
    }

    list = when (sort) {
        SortType.CREATED_AT -> list.sortedByDescending { it.createdAt }
        SortType.PRIORITY -> list.sortedBy { priorityValue(it.priority) }
        SortType.DUE_DATE -> list.sortedWith(
            compareBy<TaskEntity> { it.dueDate ?: Long.MAX_VALUE }
                .thenByDescending { it.createdAt }
        )
    }
    list
}.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

6️⃣ Esempi di integrazione e architettura

Repository pattern: TaskRepository gestisce tutte le chiamate al database Room.

ViewModel osserva i dati dal repository tramite Flow, aggiornando la UI in modo reattivo.

Iniezione dipendenze tramite Hilt per TaskRepository e AppDatabase.

7️⃣ Come testare l’app

Importare il progetto in Android Studio

Build & Run su un emulatore o dispositivo reale

Interagire con la lista dei task, creare nuovi task, applicare filtri e ordinamenti

