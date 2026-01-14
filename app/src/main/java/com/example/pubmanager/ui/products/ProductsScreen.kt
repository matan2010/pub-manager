package com.example.pubmanager.ui.products

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pubmanager.R
import com.example.pubmanager.ui.common.CrudScaffold
import kotlinx.coroutines.launch

@Composable
fun ProductsScreen(
    products: List<ProductUi>,
    onBackClick: () -> Unit,
    onSaveNewProduct: (String, Double) -> Unit,
    onUpdateProduct: (Long, String, Double) -> Unit,
    onDeleteProductClick: (Long) -> Unit
) {
    var isAdding by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newPrice by remember { mutableStateOf("") }

    var selectedProductId by remember { mutableStateOf<Long?>(null) }

    var isEditMode by remember { mutableStateOf(false) }
    var editingProductId by remember { mutableStateOf<Long?>(null) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var pendingDeleteProduct by remember { mutableStateOf<ProductUi?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val nameW = 2f
    val priceW = 1f
    val actionsW = 2f

    CrudScaffold(
        title = stringResource(R.string.products),
        onBackClick = onBackClick,
        items = products,
        selectedId = selectedProductId,
        onSelectId = { selectedProductId = it },
        snackbarHostState = snackbarHostState,

        sidePanel = {
            if (!isAdding) {
                Button(
                    onClick = {
                        isEditMode = false
                        editingProductId = null
                        newName = ""
                        newPrice = ""
                        isAdding = true
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.add_product),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                Text(
                    text = if (isEditMode)
                        stringResource(R.string.product_update)
                    else
                        stringResource(R.string.add_product),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text(stringResource(R.string.name)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = newPrice,
                    onValueChange = { newPrice = it },
                    label = { Text(stringResource(R.string.price)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    leadingIcon = {
                        Text(
                            text = "₪",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                    }
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            val price = newPrice.replace(',', '.').toDoubleOrNull()
                            if (newName.isBlank() || price == null) return@Button

                            if (isEditMode && editingProductId != null) {
                                onUpdateProduct(editingProductId!!, newName, price)
                            } else {
                                onSaveNewProduct(newName, price)
                            }

                            newName = ""
                            newPrice = ""
                            isAdding = false
                            isEditMode = false
                            editingProductId = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            if (isEditMode) Icons.Default.Edit else Icons.Default.Save,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (isEditMode)
                                stringResource(R.string.update)
                            else
                                stringResource(R.string.save),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            newName = ""
                            newPrice = ""
                            isAdding = false
                            isEditMode = false
                            editingProductId = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            }
        },

        tableHeader = { hasSelection ->
            Text(
                text = stringResource(R.string.name),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(nameW)
            )

            Text(
                text = stringResource(R.string.price),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(priceW)
            )

            Row(
                modifier = Modifier
                    .weight(actionsW)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {

                    Button(
                        onClick = {
                            val p = products.firstOrNull { it.id == selectedProductId } ?: return@Button
                            isAdding = true
                            isEditMode = true
                            editingProductId = p.id
                            newName = p.name
                            newPrice = p.price.toString()
                        },
                        enabled = hasSelection,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA726))
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.update),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip
                        )
                    }

                    Button(
                        onClick = {
                            pendingDeleteProduct =
                                products.firstOrNull { it.id == selectedProductId }
                            if (pendingDeleteProduct != null) showDeleteDialog = true
                        },
                        enabled = hasSelection,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.delete),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }
        },

        rowContent = { product, isSelected, onClick ->
            val bg =
                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                else Color.Transparent

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bg, RoundedCornerShape(12.dp))
                    .clickable { onClick() }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = product.name,
                    modifier = Modifier.weight(nameW),
                    fontSize = 18.sp
                )

                Text(
                    text = product.price.toString(),
                    modifier = Modifier.weight(priceW),
                    fontSize = 18.sp
                )

                Row(
                    modifier = Modifier
                        .weight(actionsW)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) { }
            }
        },

        deleteDialog = {
            if (showDeleteDialog && pendingDeleteProduct != null) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text(stringResource(R.string.delete_product)) },
                    text = {
                        Text(
                            stringResource(R.string.are_you_sure_you_want_to_delete_the_product) +
                                    " \"${pendingDeleteProduct!!.name}\"?"
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                onDeleteProductClick(pendingDeleteProduct!!.id)
                                showDeleteDialog = false
                                pendingDeleteProduct = null
                                selectedProductId = null
                            }
                        ) { Text(stringResource(R.string.yes)) }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                                pendingDeleteProduct = null
                            }
                        ) { Text(stringResource(R.string.no)) }
                    }
                )
            }
        }
    )
}
