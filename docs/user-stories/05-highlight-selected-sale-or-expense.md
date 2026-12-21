# User Story 05: Highlight the selected Sale or Expense button

## User story

> As a community user, I want the Sale and Expense buttons to visually
> indicate which option I have selected by highlighting the selected button
> and dulling the unselected button, so that I can easily identify my
> transaction type and avoid confusion when entering financial data.

## Definition of done

The Sale and Expense buttons have distinct visual states. When a user
selects one option, the selected button is highlighted with a clear color,
while the unselected button becomes muted or gray. The selection updates
immediately when switching between options, and only one option can be
selected at a time.

## Documentation

### Terms used here

| Term | Meaning in the app |
|---|---|
| Data Entry card | The card on the **Report** tab where a sale or expense is typed in. It starts with the question "Is this a sale or an expense?" and the two buttons. |
| Type buttons | The two buttons under that question: **+ Sale** and **- Expense** (Spanish **+ Venta** / **- Gasto**, and so on). Tapping one picks the transaction type; it does not save anything. |
| Transaction type | Whether the entry being typed is a sale (money in) or an expense (money out). In code, `isExpense`: `null` = not picked yet, `false` = sale, `true` = expense. |
| Selected | The type button the user picked last. Exactly one button is selected once a pick is made. |
| Unselected | The other button once a pick is made. It still works: tapping it switches the type. |
| Not picked yet | The state when the Report tab first opens, before either button is tapped. No form fields are shown yet. |
| Sale color / expense color | Green for sales and red for expenses, the colors the app already uses for them (green **Save** for a sale, red **Save** for an expense, green and red badges on the totals). |
| Muted | Light gray fill with dark gray text and no outline or icon. Clearly "off", but still readable. |

### Problem today

The type buttons were added by PR #7 in the original repository. They
already change color, but three things still cause confusion:

1. **Before a pick, both buttons look switched off.** With nothing picked,
   both use the same light gray (`#EFEFEF`) with gray text, which is also
   exactly how an unselected button looks. A new user sees two gray
   buttons that look disabled and cannot tell that a choice is waiting.
2. **Color is the only signal.** The selected button is green or red and
   the other gray, with nothing else to tell them apart. Someone who has
   trouble telling colors apart, or who uses the phone in bright sun, has
   only a color change to go on. TalkBack reads both as plain buttons
   ("+ Sale, button") and never says which one is selected.
3. **The selected text is hard to read.** White text on the app's bright
   green (`#10B97A`) has a contrast of 2.6 to 1, and on its bright red
   (`#F0554C`) 3.4 to 1. Android's accessibility guidance asks for 4.5 to 1
   for text this size. The unselected gray text on gray is 4.3 to 1, also
   just under.

### How it will work

1. **Three looks, one per state.** Each type button is always in exactly
   one of these states:

   | State | When | Look |
   |---|---|---|
   | Ready | Nothing picked yet (both buttons) | White fill, a 1dp outline and text in the button's own color (dark green for Sale, dark red for Expense). Looks tappable, neither looks chosen. |
   | Selected | This button was picked | Solid fill in the button's own color (dark green `#047857` for Sale, dark red `#B91C1C` for Expense), white text, and a check mark before the label. |
   | Muted | The other button was picked | Light gray fill (`#EFEFEF`), dark gray text (`#616161`), no outline and no check mark. |

2. **Picking.** Tapping **+ Sale** makes it Selected and **- Expense**
   Muted, and the other way round. The look changes on the same tap, with
   no animation delay, and the matching form fields appear (as today).
3. **Only one at a time.** Both buttons read from the single `isExpense`
   value, so it is impossible for both to be Selected, or for one to be
   Selected while the other is Ready. Tapping the button that is already
   selected leaves it selected; there is no way to go back to "nothing
   picked" except leaving the tab, since that would hide fields the user
   may have filled in.
4. **Switching keeps what was typed.** Switching from Sale to Expense keeps
   the description, amount and date already typed (as today); liters are
   not used for expenses (story 03).
5. **Edit follows the entry.** Tapping **Edit** on a recent record picks
   that record's type, so the matching button becomes Selected (as today,
   now with the new look).
6. **Not by color alone.** The Selected button has a check mark and a solid
   fill; the Muted one has neither. Each button tells TalkBack whether it
   is selected, so TalkBack says "Selected" with the picked label. Android
   supplies that word in the phone's language.
7. **Readable colors.** The Selected fill uses darker shades of the same
   green and red, so white text reaches 5.5 to 1 (Sale) and 6.5 to 1
   (Expense). Muted text is darkened to reach 5.4 to 1. The Ready outline
   and text use the same dark shades on white (5.5 and 6.5 to 1). The
   brighter green and red stay everywhere else in the app.
8. **Languages.** No new words are shown. The button labels and the
   question already exist in English, Spanish, Portuguese and Swahili
   (stories 02 and 04). The check mark is a picture with no text, and the
   "Selected" words come from Android itself.

### What is stored

Nothing new. The transaction type is already saved with each entry
(`isExpense` / `type`, stories 01 and 03). This story only changes how the
two buttons look and how they are announced.

### Limits and assumptions

- The colors stay green for Sale and red for Expense, matching the rest of
  the app, only darker. If the team prefers other colors, they are two
  values in `AppColors` (`SaleSelected`, `ExpenseSelected`).
- The selection is not remembered when the app is closed or the tab is
  rebuilt, as today. The Report tab opens in "nothing picked" each time, so
  the user always makes a deliberate choice.
- The button labels keep their **+** and **-** signs from story 04. They
  are not changed here.
- Only the type buttons on the Data Entry card change. The type filter on
  the Records tab is a drop-down list, not a pair of buttons, and is not
  part of this story.
- Dark mode is not covered: the app draws its own light colors today.

## Tasks

- [x] T1. Add `TypeButtonState` (`READY`, `SELECTED`, `MUTED`) and a pure
      function `typeButtonState(buttonIsExpense, selected: Boolean?)` that
      returns READY for both when `selected` is null, SELECTED for the
      matching button and MUTED for the other.
- [x] T2. Add the colors to `AppColors`: `SaleSelected #047857`,
      `ExpenseSelected #B91C1C`, `MutedFill #EFEFEF`, `MutedText #616161`.
      Add `typeButtonColors(buttonIsExpense, state)` returning fill, text
      and outline colors for each state, as in the table in How it will
      work 1.
- [x] T3. Add a `TransactionTypeToggle(isExpense, onSelect)` composable in
      its own file: a row of two equal buttons using T1 and T2, a check
      mark icon on the Selected button only, `selectableGroup` on the row
      and a `selected` semantics flag on each button so TalkBack reads the
      state.
      Tapping a button calls `onSelect(false)` for Sale and `onSelect(true)`
      for Expense; the look comes only from `isExpense`, so it updates on
      the same tap.
- [x] T4. Replace the two inline buttons in `WaterSalesAccountingScreen`
      with `TransactionTypeToggle`. Leave the form fields, Save buttons,
      Edit and switching behavior unchanged.
- [x] T5. Unit tests (`TransactionTypeToggleTest`): (a) null gives READY
      for both; (b) for each pick, exactly one button is SELECTED and the
      other MUTED; (c) switching the pick swaps the states; (d) every state
      has text contrast of at least 4.5 to 1 against its fill (and the
      Ready outline at least 3 to 1 against white); (e) Selected uses the
      sale color for Sale and the expense color for Expense, Muted uses the
      same gray for both, and Selected and Muted fills differ for each
      button. `StringResourcesTest` still checks that `add_sale`,
      `add_expense` and `transaction_type_question` exist in all four
      languages.
- [x] T6. Copy this story into `docs/user-stories/` in the repository.
- [x] T7. Build and run all unit tests.
- [x] T8. Verify on the emulator: (a) on opening the Report tab, both
      buttons show the Ready look; (b) tapping + Sale shows it Selected
      (dark green, check mark) and - Expense Muted, with the sale fields;
      (c) tapping - Expense swaps the looks on the same tap and shows the
      expense fields, with the description and amount kept; (d) tapping the
      selected button again changes nothing; (e) Edit on an expense record
      selects - Expense; (f) in Spanish, Portuguese and Swahili the labels
      fit and the looks are the same; (g) the accessibility tree reports
      the picked button as checked and the other as not checked (Compose
      reports the `selected` flag as `checked` outside tabs), and TalkBack
      says "Selected".

## Logical review

Each pass compared the user story, the definition of done, the
documentation and the tasks, and fixed whatever did not line up before the
next pass.

### Pass 1

| # | Mismatch found | Fix |
|---|---|---|
| 1 | The app already colors the selected button, so a task list that only "adds highlighting" would change nothing visible. The real gaps had not been named. | Problem today lists what still confuses: identical gray before a pick, color as the only signal, low-contrast text. Every task points at one of those. |
| 2 | The definition of done covers "when a user selects one option" but says nothing about before a pick. If the start state reused the Muted look, both buttons would look "dulled" with nothing selected, which is today's confusion. | Added the Ready state (How it will work 1, T1) so Muted only ever appears next to a Selected button. |
| 3 | "Highlighted with a clear color" was met with white on bright green at 2.6 to 1, which is not clear in sunlight or for low vision. | Darker sale and expense shades (How it will work 7, T2), checked by a contrast test (T5d). |
| 4 | "Muted or gray" could be read as disabled. A disabled-looking button that still switches the type would be its own confusion, and a truly disabled one would stop the user from switching. | Muted stays tappable and readable (Terms, How it will work 2), and its text has to pass 4.5 to 1 (T5d). |

### Pass 2

| # | Mismatch found | Fix |
|---|---|---|
| 5 | "Easily identify my transaction type" fails for a user who cannot tell green from gray, or who uses TalkBack, when color is the only change. | Check mark on the Selected button and selected/not-selected announcements (How it will work 6, T3, T8g). |
| 6 | "Only one option can be selected at a time" had no task proving it. | One `isExpense` value drives both buttons (How it will work 3, T3); T5b and T5c test that exactly one is Selected for every pick. |
| 7 | "Updates immediately" could be broken by an animated color fade, which leaves both buttons half-colored for a moment. | No animation; the look is read straight from `isExpense` on the same tap (How it will work 2, T3), checked in T8c. |
| 8 | Tapping the selected button again was not defined. Toggling it off would hide fields with typed text in them. | Re-tapping keeps it selected (How it will work 3), checked in T8d. |

### Pass 3

| # | Mismatch found | Fix |
|---|---|---|
| 9 | The coordinator's process asks for translations, but this story adds no visible words. Adding a text label such as "Selected" would crowd the buttons in Swahili and Portuguese. | Documented that no new strings are needed (How it will work 8): the check mark is an icon and the spoken "Selected" comes from Android in the phone's language. T5 keeps the existing labels covered in all four languages and T8f checks they fit. |
| 10 | The Edit button sets the type too. If the new toggle kept its own state, Edit would change the form but not the highlight. | The toggle has no state of its own and reads `isExpense` (T3), so Edit updates it (How it will work 5, T8e). |
| 11 | Changing the green and red everywhere would touch the Save buttons and totals, which are outside the story. | The darker shades are used only by the type buttons (How it will work 7, Limits). |

### Pass 4

| # | Mismatch found | Fix |
|---|---|---|
| 12 | T5e only checked that Selected and Muted differ for one button. A bug where Muted Sale looked like Selected Expense would pass. | T5e now also checks Selected Sale is the sale color, Selected Expense the expense color, and Muted the same gray for both. |
| 13 | The Ready outline was in the look table but had no contrast check. | T5d checks the outline at 3 to 1 against white (the guideline for non-text parts). |

### Pass 5

No mismatches found. The story maps as follows: highlight the selected
button (Selected look, T1–T3), dull the unselected one (Muted look, T1–T2),
easily identify the type (check mark, readable colors, TalkBack: T2, T3,
T5d), avoid confusion (Ready state before a pick, Muted still tappable). The
definition of done maps as follows: distinct visual states (three-look
table, T5e), clear color (T2, T5d), muted or gray (Muted, T2), updates
immediately (T3, T8c), only one selected (T3, T5b–c). T8 checks them on the
emulator.

### Pass 6 (during implementation, T3)

| # | Mismatch found | Fix |
|---|---|---|
| 14 | T3 said to put a `selectable` click handler with the radio-button role on each `Button`. A `Button` already handles its own tap, so this would stack two tap targets on one button, and TalkBack could read it twice. | Each button keeps its own tap and adds only a `selected` flag; the row is still a `selectableGroup`. TalkBack still says "Selected" for the picked button (How it will work 6 and T3 updated). |

### Pass 7 (during verification, T8)

| # | Mismatch found | Fix |
|---|---|---|
| 15 | T8g expected `selected="true"` in the accessibility dump. Compose reports the `selected` flag as `checked` on anything that is not a tab, so the dump shows `checked="true"` on the picked button and `checked="false"` on the other. | Reworded T8g. TalkBack still says "Selected", which is what the story needs. |

## Verification (T7–T8)

Run on the Android emulator on your PC on the PR branch
(`claude/project-thread-kr7u90`). To get past sign-in, a temporary local
change was made and undone afterwards; nothing was committed.

Unit tests: 23 of 23 passed, including `TransactionTypeToggleTest` 5 of 5,
`StringResourcesTest` 6 of 6, `FinancialTermsTest` 4 of 4 and `LitersTest`
8 of 8. `assembleDebug` passed.

| Check | Result |
|---|---|
| a) On opening, both buttons show the Ready look, neither picked | Pass |
| b) + Sale: solid dark green, white text, check mark; - Expense gray; sale fields shown | Pass |
| c) With "Pump repair" and 25 typed, - Expense swaps the looks on the same tap and keeps the description and amount | Pass |
| d) Tapping - Expense again changes nothing (screenshots identical) | Pass |
| e) After switching to + Sale, Edit on the saved expense selects - Expense again | Pass |
| f) Spanish (Venta / Gasto), Portuguese (Venda / Despesa), Swahili (Mauzo / Matumizi): labels fit, same looks | Pass |
| g) Accessibility dump: picked button `checked="true"`, other `checked="false"`; TalkBack says "Selected" | Pass |

Definition of done: met. Screenshots are on the test PC in
`Pictures\story05-screens\` (`f-montage-all-languages.png` shows all three
languages).

Noted, outside this story:
- The **Save** button under the form still uses the brighter green and red,
  so it is lighter than the picked type button (Limits: only the type
  buttons change).
- The first language switch put the type back to "nothing picked", because
  changing language rebuilds the screen (Limits: the pick is not kept when
  the tab is rebuilt). Later switches kept it.
