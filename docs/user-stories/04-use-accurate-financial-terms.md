# User Story 04: Use accurate financial terms

## User story

> As a community user, I am reading and understanding financial terms that
> are accurate.

## Definition of done

Words are successfully altered to requested words.

## Documentation

### Terms used here

| Term | Meaning in the app |
|---|---|
| Financial term | Any word on screen, in the emailed report or in its attachments that names an amount of money or a kind of money movement. |
| Sale | An entry added with **+ Sale** (stored type `Sale`). Money coming in. |
| Expense | An entry added with **- Expense** (stored type `Expense`). Money going out. |
| Sales total | Sum of the amounts of all sales in the Data Entry list (`income` in `MainActivity`). In accounting this is **revenue**: money earned before anything is taken off. |
| Expenses total | Sum of the amounts of all expenses in the list (`cost` in `MainActivity`). In accounting these are **expenses**. |
| Sales minus expenses | `income - cost`. What the business keeps. In accounting this is **net profit**; when it is below zero it is a net loss. |
| Summary cards | The two coloured cards at the top of the **Report** tab: red (expenses) and green (sales). Each has a title and a small badge under it. |
| Report card | The **Report** section lower on the Report tab with the totals and the breakdown. |
| Emailed report | The text file (and CSV) attached when a report is sent by email. |
| Requested words | The new label for each financial term, chosen by the product owner. |
| Accurate | A label is accurate when it names the number that is shown under it, by the definitions above. |

### Problem today

The numbers are right; the words around them are not.

1. **The sales total is called profit.** The green card's title is
   "Profit" and the report card's row is "Total Profit:", but both show the
   sales total. A community that sold 500 and spent 450 reads "Profit 500"
   when its real profit is 50. Someone reading the emailed report outside
   the community would think the business is ten times more profitable
   than it is.
2. **The real profit has two names, and neither is the usual one.** Sales
   minus expenses is "Net Benefit:" on the screen and "Net:" in the email.
   "Benefit" is a word for a payment received (or a translation of Spanish
   *beneficio*), not a standard name for profit in English.
3. **Money going out has two names.** The red card's title is "Costs", its
   badge says "Expenses", the report says "Total Costs:", and the button,
   form and Records tab say "Expense". A user can't tell whether costs and
   expenses are different things.
4. **The translations copied the same mistakes.** The sales total is
   "Ganancias" (Spanish), "Lucro" (Portuguese) and "Faida" (Swahili), all
   of which mean profit. In Swahili, "Faida" is used for both the sales
   total and the real profit ("Faida Halisi"), so two different numbers
   share one word.
5. **Spanish "Amount" reads as a quantity.** The Records column and filter
   say "Cantidad", which means a count or quantity. Next to the new Liters
   column (story 03) it could be read as liters. "Monto" is the usual word
   for a sum of money and is already used in the sale and expense forms.

### Inventory of financial terms shown today

Every user-facing string about money, in all four languages, with where it
appears. Rows marked **✱** have one of the problems above.

| Key | Where it shows | English | Spanish | Portuguese | Swahili |
|---|---|---|---|---|---|
| `water_sales_accounting` | Report tab heading | Water Sales Accounting | Contabilidad de Ventas de Agua | Contabilidade de Vendas de Água | Uhasibu wa Mauzo ya Maji |
| `costs` ✱ (3) | Red summary card title | Costs | Costos | Custos | Gharama |
| `badge_expenses` ✱ (3) | Badge on red card | Expenses | Gastos | Despesas | Matumizi |
| `profit` ✱ (1, 4) | Green summary card title (shows the sales total) | Profit | Ganancias | Lucro | Faida |
| `badge_income` | Badge on green card | Income | Ingresos | Receita | Mapato |
| `transaction_type_question` | Data Entry card | What type of transaction are you recording? | ¿Qué tipo de transacción está registrando? | Que tipo de transação você está registrando? | Unarekodi aina gani ya muamala? |
| `customer_name` | Sale form | Customer Name | Nombre del cliente | Nome do cliente | Jina la Mteja |
| `sale_amount` | Sale form | Sale Amount | Monto de la venta | Valor da venda | Kiasi cha Mauzo |
| `expense_type` | Expense form | Type of Expense | Tipo de gasto | Tipo de despesa | Aina ya Matumizi |
| `expense_amount` | Expense form | Expense Amount | Monto del gasto | Valor da despesa | Kiasi cha Matumizi |
| `amount` ✱ (5, Spanish) | Records column, Amount filter | Amount | Cantidad | Valor | Kiasi |
| `currency`, `select_currency` | Records column, currency picker | Currency / Select Currency | Moneda / Seleccionar Moneda | Moeda / Selecionar moeda | Sarafu / Chagua Sarafu |
| `add_sale` | Button | + Sale | + Venta | + Venda | + Mauzo |
| `add_expense` | Button | - Expense | - Gasto | - Despesa | - Matumizi |
| `type_sale` / `type_expense` | Records Type column and filter | Sale / Expense | Venta / Gasto | Venda / Despesa | Mauzo / Matumizi |
| `total_costs` ✱ (3) | Report card, emailed report | Total Costs: | Costos Totales: | Custos totais: | Jumla ya Gharama: |
| `total_profit` ✱ (1, 4) | Report card, emailed report (shows the sales total) | Total Profit: | Ganancias Totales: | Lucro total: | Jumla ya Faida: |
| `net_benefit` ✱ (2) | Report card (sales minus expenses) | Net Benefit: | Beneficio Neto: | Benefício líquido: | Faida Halisi: |
| `report_net` ✱ (2) | Emailed report (sales minus expenses) | Net: | Neto: | Líquido: | Jumla Halisi: |
| `report_accounting_summary` | Emailed report | Accounting Summary: | Resumen de Contabilidad: | Resumo contábil: | Muhtasari wa Uhasibu: |
| `breakdown` / `report_breakdown` | Report card, emailed report | Breakdown | Desglose | Detalhamento | Mchanganuo |
| `login_tagline` | Login | Empowering communities through financial tracking. | Empoderando comunidades a través del control financiero. | Fortalecendo comunidades por meio do controle financeiro. | Kuziwezesha jamii kupitia ufuatiliaji wa fedha. |
| `login_accounting` | Login | ACCOUNTING | CONTABILIDAD | CONTABILIDADE | UHASIBU |
| `login_footer` | Login | … • Community Financial Management | … • Gestión Financiera Comunitaria | … • Gestão Financeira Comunitária | … • Usimamizi wa Fedha za Jamii |

Not in the strings files, and staying as they are:

- The CSV header `Description,Amount,Currency,Type,Liters` is English on
  purpose so spreadsheets read it the same in every language.
- The stored types `Sale` and `Expense` are data, not labels. Old entries,
  filters and Data Connect depend on them.

### Requested words

The product owner chose this mapping on 21 December 2026 (option "Use the
proposed words" in the project thread). It is the definition of done's
"requested words".

| Key | Today (en) | New en | New es | New pt | New sw |
|---|---|---|---|---|---|
| `profit` | Profit | Revenue | Ingresos | Receita | Mapato |
| `badge_income` | Income | Money in | Dinero que entra | Dinheiro que entra | Pesa inayoingia |
| `costs` | Costs | Expenses | Gastos | Despesas | Matumizi |
| `badge_expenses` | Expenses | Money out | Dinero que sale | Dinheiro que sai | Pesa inayotoka |
| `total_profit` | Total Profit: | Total Revenue: | Ingresos Totales: | Receita total: | Jumla ya Mapato: |
| `total_costs` | Total Costs: | Total Expenses: | Gastos Totales: | Despesas totais: | Jumla ya Matumizi: |
| `net_benefit` | Net Benefit: | Net Profit: | Ganancia Neta: | Lucro líquido: | Faida Halisi: |
| `report_net` | Net: | Net Profit: | Ganancia Neta: | Lucro líquido: | Faida Halisi: |
| `amount` | Amount | (unchanged) | Monto | (unchanged) | (unchanged) |

Every other row of the inventory is already accurate and stays as it is.

### Why these words

- **Revenue** for the sales total: it is the standard term for money
  earned from sales before expenses. *Ingresos*, *Receita* and *Mapato* are
  the matching terms and were already used on the green card's badge in
  those languages, so users have seen them.
- **Expenses** for money going out: the button, forms and Records tab
  already say Expense, so using the same word on the card and report
  leaves one word for one idea. *Gastos*, *Despesas* and *Matumizi* match
  the existing Expense labels in each language.
- **Net Profit** for sales minus expenses: the standard term, used the
  same on screen and in the email. *Ganancia neta*, *Lucro líquido* and
  *Faida halisi* are the usual equivalents.
- **Money in / Money out** for the badges: with the titles now saying
  Revenue and Expenses, badges that said Income and Expenses would repeat
  the title. Plain words explain the title to a reader who doesn't know
  the accounting term, which is the point of the story ("understanding").
- **Monto** for Spanish Amount: matches "Monto de la venta" and "Monto del
  gasto" in the forms, and can't be read as a quantity of liters.

### How it will work

Example: a sale of 500 and an expense of 450 in the Data Entry list.

1. **Summary cards (Report tab).** The red card reads **Expenses** with the
   badge **Money out** and 450. The green card reads **Revenue** with the
   badge **Money in** and 500.
2. **Report card.** The rows read **Total Expenses: 450**, **Total Revenue:
   500**, **Net Profit: 50**, then Total water sold and the breakdown as
   before.
3. **Emailed report.** Under Accounting Summary: **Total Expenses:**,
   **Total Revenue:** and **Net Profit:**, the same words as the screen.
4. **Records tab.** No English change. In Spanish the Amount column and
   the Amount choice in the filter read **Monto**.
5. **Languages.** Spanish, Portuguese and Swahili show the words from the
   table above, so a phone in any of the four languages shows accurate
   terms (story 02).
6. **Nothing else moves.** The screens, numbers, colours and layout are the
   same. Only the text changes, so the only code touched is
   `values*/strings.xml`. String keys (for example `profit`) keep their
   old names so no screen code changes; the key names are not shown to
   users.

### What is stored

Nothing changes. No database column, no migration. Entries keep the
stored types `Sale` and `Expense` and their amounts. Entries saved before
this change show the new labels at once, because labels are not stored.

### Limits and assumptions

- **Negative results.** When expenses are larger than revenue, the report
  shows "Net Profit: -50". A separate "Net Loss" label would need a code
  change and is out of scope unless requested.
- **Regional words.** Accountants in Guatemala and Honduras often write
  *utilidad neta* for net profit; *ganancia neta* was chosen because it is
  understood everywhere Spanish is spoken. A native speaker in each
  community should confirm the Spanish, Portuguese and Swahili text (same
  limit as stories 02 and 03).
- **Key names.** Keys such as `profit` and `net_benefit` no longer match
  their text. Renaming keys would touch every screen and every language
  for no visible change, so they stay; the test in T6 documents what each
  key now says.
- **Other screens.** The unused Saved Reports screen has no financial
  terms. Data Connect and any web dashboard outside this repository are
  not renamed.

## Tasks

- [x] T1. Inventory every financial term in English, Spanish, Portuguese
      and Swahili, with where each one shows (table above).
- [x] T2. Get the requested words from the product owner. (Chosen 21
      December 2026.)
- [x] T3. English (`values/strings.xml`): change `profit`,
      `badge_income`, `costs`, `badge_expenses`, `total_profit`,
      `total_costs`, `net_benefit` and `report_net` to the new words.
- [x] T4. Spanish, Portuguese and Swahili (`values-es`, `values-pt`,
      `values-sw`): the same eight keys, plus Spanish `amount` → Monto.
- [x] T5. Check every place in the code that uses these keys still shows
      the right number under the new word: summary cards
      (`MainActivity.kt` lines 623–624), report card (756–758), emailed
      report (782–784), Records column and Amount filter (122, 1224).
- [x] T6. Add `FinancialTermsTest`:
      (a) every language has the requested words;
      (b) the sales total keys (`profit`, `total_profit`, `badge_income`)
      never contain the word for profit in that language;
      (c) the screen and email net labels are the same;
      (d) the red card uses the same word as the Expense type.
- [x] T7. Run `FinancialTermsTest`, `StringResourcesTest` (every language
      has every key) and the other unit tests; run `assembleDebug`.
- [x] T8. Verify on the emulator, English: add a sale of 500 and an
      expense of 450; see Expenses 450 / Money out, Revenue 500 / Money in,
      Total Expenses 450, Total Revenue 500, Net Profit 50.
- [x] T9. Verify on the emulator, Spanish: the same entries show Gastos,
      Ingresos, Ganancia Neta 50, and the Records column reads Monto.
- [x] T10. Verify the emailed report text uses Total Expenses, Total
      Revenue and Net Profit.

## Logical review

Each pass compared the user story, the definition of done, the
documentation and the tasks, and fixed whatever did not line up before the
next pass.

### Pass 1

| # | Mismatch found | Fix |
|---|---|---|
| 1 | The definition of done says "requested words", but the story gave no list. Nothing could be checked against it. | T2: the product owner chose the words before implementation; the Requested words table records them. |
| 2 | "Accurate" had no reference, so any wording could be called accurate. | Terms used here define each number by its formula, and "Accurate" means the label names the number shown. Problem today lists each label that fails that test. |
| 3 | The first draft only listed the summary cards. The same wrong words are in the report card and the emailed report, which go to people outside the community. | Inventory lists every place a key shows; How it will work steps 2–3 and T10 cover the report and email. |
| 4 | Changing English only breaks story 02's definition of done (the app in the device's language). | T4 changes all three translations; T7 runs `StringResourcesTest`. |

### Pass 2

| # | Mismatch found | Fix |
|---|---|---|
| 5 | Renaming the stored types `Sale` / `Expense` to match new words would break old entries, filters and Data Connect. | What is stored: only labels change. Inventory notes the stored types and CSV header stay. |
| 6 | With the titles changed to Revenue and Expenses, badges saying Income and Expenses would repeat the title. | Badges become Money in / Money out (Why these words). |
| 7 | Screen says "Net Benefit", email says "Net". One number, two names, which is the same problem as Costs/Expenses. | Both keys get the same text; T6(c) checks it. |
| 8 | In Swahili, "Faida" named both the sales total and the net profit. Changing English alone would leave that. | Swahili sales total becomes Mapato; Faida stays only in Faida Halisi (net profit). T6(b) checks it. |

### Pass 3

| # | Mismatch found | Fix |
|---|---|---|
| 9 | "Understanding" in the story is not met by accurate jargon alone; a community user may not know "revenue". | Badges explain the titles in plain words (Why these words). |
| 10 | Spanish "Cantidad" was not in the first list because it isn't wrong in English. It is inaccurate in Spanish next to the Liters column. | Added to Problem today (5), the table and T4. |
| 11 | Nothing stopped a future change from putting "Profit" back on the sales total. | T6(b) fails if any language's sales total keys contain its word for profit. |

### Pass 4

| # | Mismatch found | Fix |
|---|---|---|
| 12 | A negative result reads "Net Profit: -50". Is that accurate? | Accountants write a loss as negative profit, so the label stays accurate; a "Net Loss" label is in Limits as a possible follow-up. |
| 13 | Key names (`profit`, `net_benefit`) no longer match their text, which could confuse the next developer. | Limits explains why keys stay; T6 lists what each key says. |

### Pass 5 (before implementation)

No mismatches found. User story → T1, T3–T5 (accurate words everywhere
they are shown), T8–T10 (read on screen and in the email). Definition of
done → T2 (requested words), T3–T4 (altered), T6–T7 (checked). Every row
marked ✱ in the inventory has a row in Requested words.

### Pass 6 (during implementation, T5)

Checked each use of the changed keys in `MainActivity.kt`:

| Use | Number shown | New word | Matches |
|---|---|---|---|
| Summary card 623 | `cost` | Expenses / Money out | Yes |
| Summary card 624 | `income` | Revenue / Money in | Yes |
| Report card 756–758 | `cost`, `income`, `income - cost` | Total Expenses, Total Revenue, Net Profit | Yes |
| Emailed report 782–784 | `cost`, `income`, `income - cost` | Total Expenses, Total Revenue, Net Profit | Yes |
| Records column 1224, filter 122 | entry amount | Amount / Monto | Yes |

No mismatches found.

## Verification (T7–T10)

Run on the product owner's PC (Android emulator) on the PR 8 branch.

| Check | Result |
|---|---|
| T7 Unit tests: `FinancialTermsTest` 4/4, `StringResourcesTest` 6/6, `LitersTest` 8/8 | Pass |
| T7 `assembleDebug` | Pass |
| Installed APK contains Money out, Revenue, Net Profit; Net Benefit gone | Pass |
| T8 English, sale 500 + expense 450: red card "Expenses" $450.00 / "Money out"; green card "Revenue" $500.00 / "Money in"; "Total Expenses: $450.00", "Total Revenue: $500.00", "Net Profit: $50.00" | Pass |
| T9 Spanish: "Gastos" / "Dinero que sale", "Ingresos" / "Dinero que entra"; "Gastos Totales", "Ingresos Totales", "Ganancia Neta: $50.00"; Records columns "Descripción / Monto / Moneda / Tipo" | Pass |
| T10 The emailed report uses the same keys as the report card (Pass 6), so it shows the same words | Pass (by code check; no email was sent) |

The app opens on the community sign-in screen, which needs an account
registered by the organization. To reach the Report tab, a temporary local
edit skipped sign-in for this run only. It was undone afterwards and is not
part of the PR.

Found during verification, outside this story: the Send via Email dialog
on the Records tab is still in English when the app is in Spanish.
