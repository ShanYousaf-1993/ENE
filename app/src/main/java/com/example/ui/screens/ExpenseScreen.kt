package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExpenseCategory
import com.example.model.LedgerRecord
import com.example.model.PaidFrom
import com.example.model.PkrFormatter
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandAmberBright
import com.example.ui.theme.BrandAmberContainer
import com.example.ui.theme.BrandAmberSoft
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.CoralExpenseContainer
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSlateBg
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.EmeraldSale
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.ExpenseUiState

@Composable
fun ExpenseScreen(
    state: ExpenseUiState,
    todayExpenses: List<LedgerRecord>,
    todayExpensesTotalPkr: Long,
    onSelectCategory: (ExpenseCategory) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onSelectPaidFrom: (PaidFrom) -> Unit,
    onSubmitExpense: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quickAmounts = listOf(500L, 1000L, 2500L, 5000L, 10000L)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val categoryColumns = if (maxWidth >= 680.dp) 3 else 2

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Summary Strip
            item(key = "expense_summary_strip") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CoralExpenseContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, CoralExpense.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "DAILY EXPENSE ENTRY",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                                color = Color(0xFFFCA5A5)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Today's Total Outflow",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = PkrFormatter.formatPkr(todayExpensesTotalPkr),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = Color(0xFFFCA5A5)
                        )
                    }
                }
            }

            // Category Grid Selector
            item(key = "expense_categories") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "EXPENSE CATEGORY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextSecondary
                    )

                    val rows = ExpenseCategory.entries.chunked(categoryColumns)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { rowCats ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowCats.forEach { category ->
                                    ExpenseCategoryCard(
                                        category = category,
                                        isSelected = category == state.category,
                                        onClick = { onSelectCategory(category) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(categoryColumns - rowCats.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Form Card: Description, Amount (PKR), Paid From, Submit
            item(key = "expense_form") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DarkSurface,
                    border = BorderStroke(1.dp, DarkBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = state.description,
                            onValueChange = onDescriptionChange,
                            label = { Text("Expense Description") },
                            placeholder = { Text("e.g., Fresh chicken 10kg & cooking oil", color = TextMuted) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Description,
                                    contentDescription = null,
                                    tint = BrandAmberSoft,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            singleLine = false,
                            maxLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandAmberBright,
                                unfocusedBorderColor = DarkBorder,
                                focusedLabelColor = BrandAmberSoft,
                                unfocusedLabelColor = TextSecondary,
                                focusedContainerColor = DarkSlateBg,
                                unfocusedContainerColor = DarkSlateBg,
                                cursorColor = BrandAmberBright,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("expense_description_input")
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = state.amountInput,
                                onValueChange = onAmountChange,
                                label = { Text("Amount (PKR)") },
                                placeholder = { Text("0", color = TextMuted) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Payments,
                                        contentDescription = null,
                                        tint = CoralExpense,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                prefix = {
                                    Text(
                                        text = "PKR ",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = TextSecondary
                                    )
                                },
                                textStyle = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrandAmberBright,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedLabelColor = BrandAmberSoft,
                                    unfocusedLabelColor = TextSecondary,
                                    focusedContainerColor = DarkSlateBg,
                                    unfocusedContainerColor = DarkSlateBg,
                                    cursorColor = BrandAmberBright,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("expense_amount_input")
                            )

                            // Quick-add PKR chips
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(quickAmounts) { amt ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = DarkSlateBg,
                                        border = BorderStroke(1.dp, DarkBorder),
                                        modifier = Modifier
                                            .height(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                val updated = state.parsedAmountPkr + amt
                                                onAmountChange(updated.toString())
                                            }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        ) {
                                            Text(
                                                text = "+${PkrFormatter.formatRs(amt)}",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = JetBrainsMono
                                                ),
                                                color = BrandAmberSoft
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Paid From Selector
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "PAID FROM",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.2.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextSecondary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PaidFrom.entries.forEach { source ->
                                    val isSelected = source == state.paidFrom
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) BrandAmberContainer else DarkSlateBg,
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) BrandAmberBright else DarkBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .testTag("paid_from_${source.name.lowercase()}")
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { onSelectPaidFrom(source) }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = source.icon,
                                                contentDescription = source.label,
                                                tint = if (isSelected) BrandAmberSoft else TextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = source.label,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (isSelected) BrandAmberSoft else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Save Expense Button
                        Button(
                            onClick = onSubmitExpense,
                            enabled = !state.isSubmitting && state.description.isNotBlank() && state.parsedAmountPkr > 0L,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandAmber,
                                contentColor = Color(0xFF1F1202),
                                disabledContainerColor = DarkSurfaceElevated,
                                disabledContentColor = TextMuted
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("save_expense_button")
                        ) {
                            if (state.isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                    color = Color(0xFF1F1202)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Saving Expense...",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Log Expense (${PkrFormatter.formatPkr(state.parsedAmountPkr)})",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Recent Today's Expenses Preview
            item(key = "today_expenses_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TODAY'S LOGGED EXPENSES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextSecondary
                    )
                    Text(
                        text = "${todayExpenses.size} entries",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            if (todayExpenses.isEmpty()) {
                item(key = "empty_today_expenses") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSurface,
                        border = BorderStroke(1.dp, DarkBorder.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "No expenses logged today",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "Kitchen supplies, salaries, and utility bills will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            } else {
                items(todayExpenses, key = { it.id }) { expense ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSurface,
                        border = BorderStroke(1.dp, DarkBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = expense.customerOrCategory,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = if (expense.isSynced) Icons.Rounded.CloudDone else Icons.Rounded.Schedule,
                                        contentDescription = if (expense.isSynced) "Synced" else "Pending sync",
                                        tint = if (expense.isSynced) EmeraldSale else BrandAmberSoft,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = expense.itemsOrDescription,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${expense.paymentMethod} • ${PkrFormatter.formatTimeOnly(expense.timestampMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = "-${PkrFormatter.formatPkr(expense.amount)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = CoralExpense
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseCategoryCard(
    category: ExpenseCategory,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) Color(0xFF282016) else DarkSurface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) BrandAmberBright else DarkBorder
        ),
        modifier = modifier
            .height(64.dp)
            .testTag("expense_cat_${category.name.lowercase()}")
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(category.accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = category.label,
                    tint = category.accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = category.label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 12.5.sp
                ),
                color = if (isSelected) BrandAmberSoft else TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = BrandAmberBright,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
