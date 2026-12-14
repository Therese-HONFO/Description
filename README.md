# TodoApp - Application Android (Navigation & Layouts XML)

Application Android de gestion de tâches (Todo App) réalisée en **Kotlin** et **XML Layouts**, basée sur les maquettes et spécifications du tableau blanc.

---

## 📌 Livrable & Informations
- **Auteur & Dépôt GitHub** : N'oubliez pas d'ajouter `@beryl-07` au dépôt GitHub.
- **Vidéo de présentation (10 min max)** : Structurée selon la section ci-dessous (Interfaces, Fichiers XML, Flux de mise à jour du statut).

---

## 🚀 Prise en main facile & Installation

1. **Cloner le projet** :
   ```bash
   git clone <URL_DU_REPO>
   ```
2. **Ouvrir dans Android Studio** :
   - Ouvrir Android Studio et sélectionner *Open project*.
   - Attendre la synchronisation Gradle.
3. **Compiler et Exécuter** :
   ```bash
   ./gradlew assembleDebug
   ```
   Ou lancer sur un émulateur / appareil physique directement depuis Android Studio (*Run 'app'*).

---

## 📐 Architecture des Fichiers de Layout XML & Justification

L'application respecte scrupuleusement la maquette visuelle avec une architecture basée sur un **Single Activity Architecture** utilisant **Jetpack Navigation**.

### 1. Rôle de chaque fichier de layout XML

- [**`activity_main.xml`**](file:///C:/Users/HP/AndroidStudioProjects/MyApplicationInterface/app/src/main/res/layout/activity_main.xml) : 
  - **Rôle** : Servir de conteneur racine pour l'application. Il inclut une `MaterialToolbar` pour l'en-tête `"todo list"` et un `FragmentContainerView` (`NavHostFragment`) hébergeant les différents écrans.
- [**`fragment_todo_list.xml`**](file:///C:/Users/HP/AndroidStudioProjects/MyApplicationInterface/app/src/main/res/layout/fragment_todo_list.xml) (Écran 1 - Liste des tâches) :
  - **Rôle** : Affiche la barre supérieure de recherche/ajout rapide (`"task title"` avec le bouton `[Add]`), la `RecyclerView` contenant la liste des tâches, et le bouton d'action flottant (`FAB`) pour ajouter une tâche.
- [**`item_task.xml`**](file:///C:/Users/HP/AndroidStudioProjects/MyApplicationInterface/app/src/main/res/layout/item_task.xml) (Item individuel) :
  - **Rôle** : Définit l'apparence visuelle d'une ligne de la liste de tâches avec une `MaterialCardView` contenant la `CheckBox` de statut, le titre de la tâche, la date de fin, et l'icône de suppression (poubelle).
- [**`fragment_task_detail.xml`**](file:///C:/Users/HP/AndroidStudioProjects/MyApplicationInterface/app/src/main/res/layout/fragment_task_detail.xml) (Écran 2 - Détail de la tâche) :
  - **Rôle** : Affiche la vue détaillée d'une tâche sélectionnée. Contient le titre, le badge de statut (`Chip` "done" / "non fait"), l'icône de suppression, la date exacte et la description textuelle multiligne.
- [**`fragment_add_task.xml`**](file:///C:/Users/HP/AndroidStudioProjects/MyApplicationInterface/app/src/main/res/layout/fragment_add_task.xml) (Écran 3 - Formulaire d'ajout) :
  - **Rôle** : Formulaire complet avec les champs spécifiés sur le tableau blanc : `Title :`, `Descript :`, `End Date :` (avec sélecteur DatePicker & TimePicker), `Status :` (menu déroulant), et le bouton d'enregistrement.

### 2. Pourquoi ce découpage ?
- **Modularité et Maintenabilité** : Séparer l'activité principale des fragments permet une transition fluide entre les vues sans recharger toute l'interface.
- **Réutilisabilité (`item_task.xml`)** : Permet à la `RecyclerView` de recycler efficacement la mémoire pour chaque élément de la liste.
- **Conformité aux meilleures pratiques Android** : Utilisation de `ViewBinding` pour une interaction sécurisée avec les layouts XML sans `findViewById`.

---

## 🔄 Flux de Mise à Jour du Statut d'une Tâche (Code & Fonctions)

Ce chapitre détaille l'intégralité du flux de données et le bloc de code impliqué lors de la mise à jour du statut d'une tâche (passage de "non fait" à "done" ou inversement).

### Diagramme de flux
`User Click (CheckBox / Chip)` ➔ `TaskAdapter / TaskDetailFragment` ➔ `TaskViewModel` ➔ `TaskRepository` ➔ `LiveData Notification` ➔ `UI Auto-Refresh`

---

### Étape 1 : Action Utilisateur dans la liste ([`TaskAdapter.kt`](file:///C:/Users/HP/AndroidStudioProjects/MyApplicationInterface/app/src/main/java/com/example/myapplicationinterface/ui/TaskAdapter.kt))
Lorsque l'utilisateur coche ou décoche la `CheckBox` dans la liste, le listener `setOnCheckedChangeListener` capte l'événement et appelle la lambda `onStatusChange` :

```kotlin
// Dans TaskAdapter.kt
binding.checkBoxStatus.setOnCheckedChangeListener { _, isChecked ->
    onStatusChange(task, isChecked)
}
```

---

### Étape 2 : Transmission au Fragment ([`TodoListFragment.kt`](file:///C:/Users/HP/AndroidStudioProjects/MyApplicationInterface/app/src/main/java/com/example/myapplicationinterface/ui/TodoListFragment.kt))
Le `TodoListFragment` a configuré l'adapter en transmettant l'action au ViewModel :

```kotlin
// Dans TodoListFragment.kt
adapter = TaskAdapter(
    onItemClick = { task -> ... },
    onStatusChange = { task, isChecked ->
        // Transmet la mise à jour au ViewModel
        viewModel.toggleTaskStatus(task.id, isChecked)
    },
    onDeleteClick = { task -> ... }
)
```

---

### Étape 3 : Traitement par le ViewModel ([`TaskViewModel.kt`](file:///C:/Users/HP/AndroidStudioProjects/MyApplicationInterface/app/src/main/java/com/example/myapplicationinterface/ui/TaskViewModel.kt))
Le ViewModel délègue la modification métier au Repository :

```kotlin
// Dans TaskViewModel.kt
fun toggleTaskStatus(taskId: String, isDone: Boolean) {
    repository.toggleTaskStatus(taskId, isDone)
}
```

---

### Étape 4 : Mise à jour du Modèle de données & LiveData ([`TaskRepository.kt`](file:///C:/Users/HP/AndroidStudioProjects/MyApplicationInterface/app/src/main/java/com/example/myapplicationinterface/data/TaskRepository.kt))
Le Repository recherche la tâche concernée par son `id`, met à jour son état `isDone` en créant une copie du data class [`Task`](file:///C:/Users/HP/AndroidStudioProjects/MyApplicationInterface/app/src/main/java/com/example/myapplicationinterface/data/Task.kt), puis notifie le `MutableLiveData` :

```kotlin
// Dans TaskRepository.kt
fun toggleTaskStatus(taskId: String, isDone: Boolean) {
    val index = tasksList.indexOfFirst { it.id == taskId }
    if (index != -1) {
        val updatedTask = tasksList[index].copy(isDone = isDone)
        tasksList[index] = updatedTask
        _tasks.value = tasksList.toList() // Émission de la nouvelle liste
    }
}
```

---

### Étape 5 : Réaction et Mise à Jour de l'Interface Utilisateur
1. **Dans la Liste (`TodoListFragment`)** :
   L'observateur `viewModel.tasks.observe` reçoit la nouvelle liste et appelle `adapter.submitList()`.
   L'adapter applique automatiquement un style de **texte barré** (`Paint.STRIKE_THRU_TEXT_FLAG`) au titre si la tâche est cochée :
   ```kotlin
   if (task.isDone) {
       binding.textViewTitle.paintFlags = binding.textViewTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
   } else {
       binding.textViewTitle.paintFlags = binding.textViewTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
   }
   ```

2. **Dans l'Écran de Détail ([`TaskDetailFragment.kt`](file:///C:/Users/HP/AndroidStudioProjects/MyApplicationInterface/app/src/main/java/com/example/myapplicationinterface/ui/TaskDetailFragment.kt))** :
   L'utilisateur peut également cliquer directement sur le badge `Chip` dans la vue détaillée pour basculer son statut. La vue s'actualise dynamiquement en vert pour `"done"` et en orange pour `"non fait"`.

---

## 📁 Structure du Projet
```
com.example.myapplicationinterface
├── data/
│   ├── Task.kt             # Data class représentant une tâche
│   └── TaskRepository.kt   # Gestion de la source de données & LiveData
├── ui/
│   ├── TaskAdapter.kt      # Adapter RecyclerView avec ViewBinding
│   ├── TaskViewModel.kt    # ViewModel partagé
│   ├── TodoListFragment.kt # Fragment Liste des tâches
│   ├── TaskDetailFragment.kt # Fragment Détails de la tâche
│   └── AddTaskFragment.kt  # Fragment Formulaire d'ajout
└── MainActivity.kt         # Activité hôte et configuration Navigation
```

## 🎥 Démonstration du projet

👉 [Cliquez ici pour regarder la vidéo](https://drive.google.com/file/d/1tFqx65KpHfREwBKTl1-b7KD1iqalBgS4/view?usp=drive_link)
👉 [Cliquez ici pour regarder la vidéo](https://drive.google.com/file/d/1BaO08Gray-WdDZzBWIPSM1-j-K1Gi1QT/view?usp=drive_link)

