package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun ProfilePage(viewModel: ProfileViewModel) {

    val items by viewModel.mixed.observeAsState(emptyList())

    var showUserDialog by remember { mutableStateOf(false) }
    var showProductDialog by remember { mutableStateOf(false) }
    var showEditUserDialog by remember { mutableStateOf(false) }
    var showEditProductDialog by remember { mutableStateOf(false) }

    var selectedUser by remember { mutableStateOf<User?>(null) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE8EAF6)).windowInsetsPadding(WindowInsets.systemBars),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            Button(onClick = { showUserDialog = true }) {
                Text("➕ Додати користувача")
            }
        }

        items(items) { item ->
            when (item) {

                is ProfileItem.HeaderItem -> {
                    Text(
                        item.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A237E)
                    )
                }

                is ProfileItem.UserItem -> {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Імʼя: ${item.user.name}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("Вік: ${item.user.age}")

                            Spacer(Modifier.height(8.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        selectedUser = item.user
                                        showEditUserDialog = true
                                    }) {
                                    Text("✏️")
                                }

                                Button(
                                    onClick = { viewModel.deleteUser(item.user) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                                ) { Text("🗑️", color = Color.White) }

                                Button(
                                    onClick = {
                                        selectedUser = item.user
                                        showProductDialog = true
                                    }) {
                                    Text("➕")
                                }
                            }
                        }
                    }
                }

                is ProfileItem.ProductRowItem -> {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(item.products) { product ->
                            ProductMiniCard(
                                product = product,
                                onDelete = { viewModel.deleteProduct(product) },
                                onEdit = {
                                    selectedProduct = product
                                    showEditProductDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showUserDialog) {
        AddUserDialog(
            onDismiss = { showUserDialog = false },
            onAdd = { name, age ->
                viewModel.addUser(name, age)
                showUserDialog = false
            }
        )
    }

    if (showProductDialog && selectedUser != null) {
        AddProductDialog(
            onDismiss = { showProductDialog = false },
            onAdd = { name, price ->
                viewModel.addProduct(name, price, selectedUser!!.id)
                showProductDialog = false
            }
        )
    }

    if (showEditUserDialog && selectedUser != null) {
        EditUserDialog(
            user = selectedUser!!,
            onDismiss = { showEditUserDialog = false },
            onSave = { name, age ->
                viewModel.updateUser(selectedUser!!.copy(name = name, age = age))
                showEditUserDialog = false
            }
        )
    }

    if (showEditProductDialog && selectedProduct != null) {
        EditProductDialog(
            product = selectedProduct!!,
            onDismiss = { showEditProductDialog = false },
            onSave = { name, price ->
                viewModel.updateProduct(selectedProduct!!.copy(name = name, price = price))
                showEditProductDialog = false
            }
        )
    }
}


@Composable
fun EditUserDialog(user: User, onDismiss: () -> Unit, onSave: (String, Int) -> Unit) {
    var name by remember { mutableStateOf(user.name) }
    var age by remember { mutableStateOf(user.age.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Редагувати користувача") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Імʼя") })
                OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Вік") })
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, age.toIntOrNull() ?: user.age) }, enabled = name.isNotBlank()) {
                Text("Зберегти")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Скасувати") } }
    )
}

@Composable
fun EditProductDialog(product: Product, onDismiss: () -> Unit, onSave: (String, Double) -> Unit) {
    var name by remember { mutableStateOf(product.name) }
    var price by remember { mutableStateOf(product.price.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Редагувати продукт") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Назва") })
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Ціна") })
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, price.toDoubleOrNull() ?: product.price) }, enabled = name.isNotBlank()) {
                Text("Зберегти")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Скасувати") } }
    )
}


@Composable
fun AddUserDialog(onDismiss: () -> Unit, onAdd: (String, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новий користувач") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Імʼя") })
                OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Вік") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name, age.toIntOrNull() ?: 0) },
                enabled = name.isNotBlank()
            ) { Text("Додати") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Скасувати") } }
    )
}

@Composable
fun AddProductDialog(onDismiss: () -> Unit, onAdd: (String, Double) -> Unit) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новий товар") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Назва") })
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Ціна") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name, price.toDoubleOrNull() ?: 0.0) },
                enabled = name.isNotBlank()
            ) { Text("Додати") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Скасувати") } }
    )
}

@Composable
fun ProductMiniCard(product: Product, onDelete: () -> Unit, onEdit: () -> Unit) {
    Card(
        modifier = Modifier.width(160.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(product.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("Ціна: ${product.price} ₴", fontSize = 14.sp, color = Color.Gray)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(36.dp)
                ) {
                    Text("✏️")
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Text("🗑️")
                }
            }
        }
    }
}


