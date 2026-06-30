package com.dipannitadas.dailyto_dolistapplication

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
data class Task(

    val title: String,

    val description: String,

    val completed: Boolean = false

)
fun saveTasks(
    prefs: android.content.SharedPreferences,
    taskList: List<Task>
) {

    val data = taskList.joinToString("||") {

        "${it.title}##${it.description}##${it.completed}"

    }

    prefs.edit()
        .putString("tasks", data)
        .apply()

}

fun loadTasks(
    prefs: android.content.SharedPreferences
): List<Task> {

    val data = prefs.getString("tasks", "") ?: ""

    if (data.isEmpty()) return emptyList()

    return data.split("||").map {

        val parts = it.split("##")

        Task(
            title = parts[0],
            description = parts[1],
            completed = parts[2].toBoolean()
        )

    }

}
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContent {

            MaterialTheme {

                TodoScreen()

            }

        }

    }

}

@Composable
fun TodoScreen() {

    val context = LocalContext.current

    val prefs = context.getSharedPreferences(
        "TodoApp",
        android.content.Context.MODE_PRIVATE
    )

    var title by remember {
        mutableStateOf("")
    }

    var description by remember {
        mutableStateOf("")
    }

    var taskList by remember {

        mutableStateOf(
            loadTasks(prefs)
        )

    }
    var editIndex by remember {
        mutableStateOf(-1)
    }

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    var deleteIndex by remember {
        mutableStateOf(-1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Daily To-Do List",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))
        Text("Total : ${taskList.size}")

        Text(
            "Completed : ${
                taskList.count { it.completed }
            }"
        )

        Text(
            "Pending : ${
                taskList.count { !it.completed }
            }"
        )

        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(

            value = title,

            onValueChange = {

                title = it

            },

            label = {

                Text("Task Title")

            },

            modifier = Modifier.fillMaxWidth()

        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(

            value = description,

            onValueChange = {

                description = it

            },

            label = {

                Text("Description")

            },

            modifier = Modifier.fillMaxWidth()

        )
        Spacer(modifier = Modifier.height(20.dp))

        Button(

            modifier = Modifier.fillMaxWidth(),

            onClick = {

                if(title.isBlank()){

                    Toast.makeText(
                        context,
                        "Title cannot be empty",
                        Toast.LENGTH_SHORT
                    ).show()

                }else{

                    if(editIndex==-1){

                        taskList = taskList + Task(
                            title,
                            description
                        )
                        saveTasks(
                            prefs,
                            taskList
                        )

                    }else{

                        val list = taskList.toMutableList()

                        list[editIndex] = Task(
                            title = title,
                            description = description,
                            completed = list[editIndex].completed
                        )

                        taskList = list
                        saveTasks(
                            prefs,
                            taskList
                        )

                        editIndex = -1

                    }

                    title = ""
                    description = ""

                }

            }

        ) {

            Text(
                if(editIndex==-1)
                    "Add Task"
                else
                    "Update Task"
            )

        }
        Spacer(modifier = Modifier.height(20.dp))
        LazyColumn(
                modifier = Modifier.weight(1f)
                ) {

            items(taskList.indices.toList()) { index ->

                val task = taskList[index]

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Checkbox(

                                checked = task.completed,

                                onCheckedChange = { checked ->

                                    val list = taskList.toMutableList()

                                    list[index] = Task(
                                        title = list[index].title,
                                        description = list[index].description,
                                        completed = checked
                                    )

                                    taskList = list
                                    saveTasks(
                                        prefs,
                                        taskList
                                    )
                                }

                            )

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = task.title,
                                    fontWeight = FontWeight.Bold,
                                    color = if (task.completed) Color.Gray else MaterialTheme.colorScheme.onSurface,
                                    textDecoration = if (task.completed)
                                        TextDecoration.LineThrough
                                    else
                                        TextDecoration.None
                                )

                                if(task.description.isNotBlank()){

                                    Text(
                                        text = task.description,
                                        color = if (task.completed) Color.Gray else MaterialTheme.colorScheme.onSurface,
                                        textDecoration = if (task.completed)
                                            TextDecoration.LineThrough
                                        else
                                            TextDecoration.None
                                    )

                                }

                            }

                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {

                            Button(

                                onClick = {

                                    title = task.title

                                    description = task.description

                                    editIndex = index

                                }

                            ) {

                                Text("Edit")

                            }

                            Button(

                                onClick = {

                                    deleteIndex = index

                                    showDeleteDialog = true

                                }

                            ) {

                                Text("Delete")

                            }

                        }

                    }

                }

            }

        }
    }
    if(showDeleteDialog){

        AlertDialog(

            onDismissRequest = {

                showDeleteDialog = false

            },

            title = {

                Text("Delete Task")

            },

            text = {

                Text("Are you sure?")

            },

            confirmButton = {

                TextButton(

                    onClick = {

                        val list = taskList.toMutableList()

                        list.removeAt(deleteIndex)

                        taskList = list
                        saveTasks(
                            prefs,
                            taskList
                        )

                        showDeleteDialog = false

                    }

                ) {

                    Text("Yes")

                }

            },

            dismissButton = {

                TextButton(

                    onClick = {

                        showDeleteDialog = false

                    }

                ) {

                    Text("No")

                }

            }

        )

    }
}
