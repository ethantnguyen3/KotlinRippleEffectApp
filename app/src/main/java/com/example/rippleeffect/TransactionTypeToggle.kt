package com.example.rippleeffect

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * The Sale / Expense buttons on the Data Entry card.
 * See docs/user-stories/05-highlight-selected-sale-or-expense.md.
 */

/** How one type button looks. */
enum class TypeButtonState {
    /** Nothing picked yet: outlined, in the button's own color. */
    READY,
    /** This button was picked: solid color, white text, check mark. */
    SELECTED,
    /** The other button was picked: gray, still tappable. */
    MUTED,
}

/**
 * @param buttonIsExpense true for the Expense button, false for the Sale button.
 * @param selected the current pick: null = nothing yet, false = sale, true = expense.
 */
fun typeButtonState(buttonIsExpense: Boolean, selected: Boolean?): TypeButtonState = when (selected) {
    null -> TypeButtonState.READY
    buttonIsExpense -> TypeButtonState.SELECTED
    else -> TypeButtonState.MUTED
}

/** Fill, text and outline colors for one type button. [border] is null when there is no outline. */
data class TypeButtonColors(val container: Color, val content: Color, val border: Color?)

fun typeButtonColors(buttonIsExpense: Boolean, state: TypeButtonState): TypeButtonColors {
    val own = if (buttonIsExpense) AppColors.ExpenseSelected else AppColors.SaleSelected
    return when (state) {
        TypeButtonState.READY -> TypeButtonColors(container = AppColors.Surface, content = own, border = own)
        TypeButtonState.SELECTED -> TypeButtonColors(container = own, content = Color.White, border = null)
        TypeButtonState.MUTED -> TypeButtonColors(container = AppColors.MutedFill, content = AppColors.MutedText, border = null)
    }
}

/**
 * Two equal buttons. The look comes only from [isExpense], so it changes on the
 * same tap and only one button can ever be selected.
 */
@Composable
fun TransactionTypeToggle(isExpense: Boolean?, onSelect: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(top = 8.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TypeButton(buttonIsExpense = false, isExpense = isExpense, label = stringResource(R.string.add_sale), onSelect = onSelect)
        TypeButton(buttonIsExpense = true, isExpense = isExpense, label = stringResource(R.string.add_expense), onSelect = onSelect)
    }
}

@Composable
private fun RowScope.TypeButton(buttonIsExpense: Boolean, isExpense: Boolean?, label: String, onSelect: (Boolean) -> Unit) {
    val state = typeButtonState(buttonIsExpense, isExpense)
    val colors = typeButtonColors(buttonIsExpense, state)
    Button(
        onClick = { onSelect(buttonIsExpense) },
        colors = ButtonDefaults.buttonColors(containerColor = colors.container, contentColor = colors.content),
        border = colors.border?.let { BorderStroke(1.dp, it) },
        elevation = if (state == TypeButtonState.SELECTED) ButtonDefaults.buttonElevation() else ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        // Tells TalkBack which of the two is picked, so it says "Selected" with the label.
        modifier = Modifier
            .weight(1f)
            .semantics { selected = state == TypeButtonState.SELECTED }
    ) {
        if (state == TypeButtonState.SELECTED) {
            // Not by color alone: the picked button also gets a check mark (decorative; the state is announced above).
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp).align(Alignment.CenterVertically))
            Spacer(Modifier.width(6.dp))
        }
        Text(label)
    }
}
