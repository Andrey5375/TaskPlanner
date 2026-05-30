package com.example.taskplannerapp.presentation.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.taskplannerapp.di.AppModule
import com.example.taskplannerapp.domain.model.Task
import com.example.taskplannerapp.ui.theme.GradientEnd
import com.example.taskplannerapp.ui.theme.GradientStart
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskScreen(
    existingTask: Task? = null,
    onSaved: () -> Unit,
    onBack: () -> Unit,
    viewModel: AddEditTaskViewModel = viewModel(
        factory = AddEditTaskViewModelFactory(
            AppModule.provideCreateTaskUseCase(),
            AppModule.provideUpdateTaskUseCase()
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEdit = existingTask != null

    var title by remember { mutableStateOf(existingTask?.title ?: "") }
    var description by remember { mutableStateOf(existingTask?.description ?: "") }
    var dueDate by remember { mutableStateOf(existingTask?.dueDate ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onSaved()
    }

    // Date Picker Dialog
    if (showDatePicker) {
        val today = Calendar.getInstance()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = today.timeInMillis
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val cal = Calendar.getInstance()
                            cal.timeInMillis = millis
                            val year = cal.get(Calendar.YEAR)
                            val month = String.format("%02d", cal.get(Calendar.MONTH) + 1)
                            val day = String.format("%02d", cal.get(Calendar.DAY_OF_MONTH))
                            dueDate = "$year-$month-$day"
                        }
                        showDatePicker = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GradientStart)
                ) {
                    Text("Выбрать")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDatePicker = false }) {
                    Text("Отмена")
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        "Выберите дату",
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp),
                        fontWeight = FontWeight.Bold,
                        color = GradientStart
                    )
                },
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = GradientStart,
                    todayDateBorderColor = GradientStart,
                    selectedDayContentColor = Color.White
                )
            )
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(GradientStart, GradientEnd)
                        )
                    )
            ) {
                TopAppBar(
                    title = {
                        Text(
                            text = if (isEdit) "Редактировать задачу" else "Новая задача",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Назад",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (isEdit) "Изменить задачу" else "Создать новую задачу",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = GradientStart
            )

            // Title field — русская клавиатура
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название *") },
                leadingIcon = {
                    Icon(Icons.Default.Title, contentDescription = null, tint = GradientStart)
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.Sentences
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GradientStart,
                    focusedLabelColor = GradientStart,
                    cursorColor = GradientStart
                )
            )

            // Description field — русская клавиатура
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание") },
                leadingIcon = {
                    Icon(Icons.Default.Description, contentDescription = null, tint = GradientStart)
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.Sentences
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GradientStart,
                    focusedLabelColor = GradientStart,
                    cursorColor = GradientStart
                )
            )

            // Date field — кнопка открывает DatePicker
            OutlinedTextField(
                value = dueDate,
                onValueChange = {},
                label = { Text("Срок выполнения") },
                leadingIcon = {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = GradientStart)
                },
                trailingIcon = {
                    TextButton(onClick = { showDatePicker = true }) {
                        Text(
                            text = if (dueDate.isBlank()) "Выбрать" else "Изменить",
                            color = GradientStart,
                            fontSize = 13.sp
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                placeholder = { Text("Не выбрано", color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GradientStart,
                    focusedLabelColor = GradientStart,
                    cursorColor = GradientStart
                )
            )

            if (dueDate.isNotBlank()) {
                TextButton(
                    onClick = { dueDate = "" },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("✕ Убрать дату", color = Color.Gray, fontSize = 13.sp)
                }
            }

            // Error
            uiState.error?.let {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "⚠ $it",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(12.dp),
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val task = (existingTask ?: Task(title = "")).copy(
                        title = title.trim(),
                        description = description.trim(),
                        dueDate = dueDate.trim().ifBlank { null }
                    )
                    viewModel.saveTask(task, isEdit)
                },
                enabled = !uiState.isLoading && title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GradientStart,
                    disabledContainerColor = GradientStart.copy(alpha = 0.4f)
                )
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text(
                        text = if (isEdit) "Сохранить изменения" else "Создать задачу",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (!isEdit) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Отмена", color = GradientStart)
                }
            }
        }
    }
}
