# User Story 04: Use accurate financial terms

## User story

> As a community user, I am reading and understanding financial terms that
> are accurate.

## Definition of done

Words are successfully altered to requested words.

## Documentation

### Terms used here

| Term | Meaning in the app (what the number really is) |
|---|---|
| Sales total | Sum of the amounts of every entry added with **+ Sale** (`income` in `MainActivity`). Money coming in before anything is taken off. In accounting this is **revenue** (or *income*). |
| Expenses total | Sum of the amounts of every entry added with **- Expense** (`cost`). Money going out. |
| Sales minus expenses | `income - cost`. What the business keeps. In accounting this is **net profit** (a loss when negative). |
| Requested words | The new label for each term, chosen by the product owner (see "Word changes"). |

### Problem today

The Report tab calls the **sales total** "Profit". Profit is what is left
after expenses, so a community that sold 500 and spent 450 reads
"Profit 500" when its real profit is 50. The same total is "Total Profit:"
in the report card and in the emailed report, and the real profit is
called "Net Benefit:" on screen but "Net:" in the email. Money going out
is called "Costs" on the card, "Expenses" on the badge under it, "Total
Costs:" in the report and "Expense" on the button, so one idea has two
names. Each translation inherited the same problems ("Ganancias",
"Lucro", "Faida" for the sales total), and Spanish "Amount" is
"Cantidad", which reads as a quantity (easy to mix up with liters) rather
than a sum of money.

### Inventory of financial terms shown today

Every user-facing string about money, in all four languages. Keys marked
**✱** are inaccurate or inconsistent today.

| Key | Where it shows | English | Spanish | Portuguese | Swahili |
|---|---|---|---|---|---|
| `water_sales_accounting` | Report tab heading | Water Sales Accounting | Contabilidad de Ventas de Agua | Contabilidade de Vendas de Água | Uhasibu wa Mauzo ya Maji |
| `costs` ✱ | Red summary card title | Costs | Costos | Custos | Gharama |
| `badge_expenses` ✱ | Badge on red card | Expenses | Gastos | Despesas | Matumizi |
| `profit` ✱ | Green summary card title (shows the **sales total**) | Profit | Ganancias | Lucro | Faida |
| `badge_income` | Badge on green card | Income | Ingresos | Receita | Mapato |
| `transaction_type_question` | Data Entry card | What type of transaction are you recording? | ¿Qué tipo de transacción está registrando? | Que tipo de transação você está registrando? | Unarekodi aina gani ya muamala? |
| `sale_amount` | Sale form | Sale Amount | Monto de la venta | Valor da venda | Kiasi cha Mauzo |
| `expense_type` | Expense form | Type of Expense | Tipo de gasto | Tipo de despesa | Aina ya Matumizi |
| `expense_amount` | Expense form | Expense Amount | Monto del gasto | Valor da despesa | Kiasi cha Matumizi |
| `amount` ✱ (es) | Records column, filter | Amount | Cantidad | Valor | Kiasi |
| `currency`, `select_currency` | Currency picker, Records column | Currency / Select Currency | Moneda / Seleccionar Moneda | Moeda / Selecionar moeda | Sarafu / Chagua Sarafu |
| `add_sale` | Button | + Sale | + Venta | + Venda | + Mauzo |
| `add_expense` | Button | - Expense | - Gasto | - Despesa | - Matumizi |
| `type_sale` / `type_expense` | Records Type column | Sale / Expense | Venta / Gasto | Venda / Despesa | Mauzo / Matumizi |
| `total_costs` ✱ | Report card, email | Total Costs: | Costos Totales: | Custos totais: | Jumla ya Gharama: |
| `total_profit` ✱ | Report card, email (shows the **sales total**) | Total Profit: | Ganancias Totales: | Lucro total: | Jumla ya Faida: |
| `net_benefit` ✱ | Report card (sales − expenses) | Net Benefit: | Beneficio Neto: | Benefício líquido: | Faida Halisi: |
| `report_net` ✱ | Email (sales − expenses) | Net: | Neto: | Líquido: | Jumla Halisi: |
| `report_accounting_summary` | Email | Accounting Summary: | Resumen de Contabilidad: | Resumo contábil: | Muhtasari wa Uhasibu: |
| `breakdown` / `report_breakdown` | Report card, email | Breakdown | Desglose | Detalhamento | Mchanganuo |
| `login_tagline` | Login | Empowering communities through financial tracking. | Empoderando comunidades a través del control financiero. | Fortalecendo comunidades por meio do controle financeiro. | Kuziwezesha jamii kupitia ufuatiliaji wa fedha. |
| `login_accounting` | Login | ACCOUNTING | CONTABILIDAD | CONTABILIDADE | UHASIBU |
| `login_footer` | Login | … • Community Financial Management | … • Gestión Financiera Comunitaria | … • Gestão Financeira Comunitária | … • Usimamizi wa Fedha za Jamii |

Also fixed in code, not in the strings files: the emailed CSV header
`Description,Amount,Currency,Type,Liters` stays English on purpose (it is
read by spreadsheets), and the stored entry types `Sale` / `Expense` never
change, so old entries, filters and Data Connect keep working.

### Word changes (proposed, waiting for the product owner)

The definition of done is "altered to requested words". The product owner
has not yet given the list, so this is the recommended mapping. Any row
the product owner replaces wins.

| Key | Today (en) | Proposed en | es | pt | sw |
|---|---|---|---|---|---|
| `costs` | Costs | Expenses | Gastos | Despesas | Matumizi |
| `badge_expenses` | Expenses | Money out | Dinero que sale | Dinheiro que sai | Pesa inayotoka |
| `profit` | Profit | Revenue | Ingresos | Receita | Mapato |
| `badge_income` | Income | Money in | Dinero que entra | Dinheiro que entra | Pesa inayoingia |
| `total_costs` | Total Costs: | Total Expenses: | Gastos Totales: | Despesas totais: | Jumla ya Matumizi: |
| `total_profit` | Total Profit: | Total Revenue: | Ingresos Totales: | Receita total: | Jumla ya Mapato: |
| `net_benefit` | Net Benefit: | Net Profit: | Ganancia Neta: | Lucro líquido: | Faida Halisi: |
| `report_net` | Net: | Net Profit: | Ganancia Neta: | Lucro líquido: | Faida Halisi: |
| `amount` | Amount | (unchanged) | Monto | (unchanged) | (unchanged) |

### How it will work

1. Only the text in `values*/strings.xml` changes. Keys stay the same so
   no screen code moves, except `report_net`, which becomes the same text
   as `net_benefit` so the screen and the email use one name.
2. All four languages change together; the inventory above is the
   checklist.
3. A unit test pins the agreed wording so the inaccurate words cannot come
   back by accident.

### What is stored

Nothing new. Saved entries keep `Sale` / `Expense`; amounts are untouched.

### Limits and assumptions

- "Net profit" is shown even when the number is negative (a loss). A
  separate "Net loss" label is out of scope unless requested.
- Translations are standard accounting terms; a native speaker in each
  community should confirm them (same limit as story 02).
- Upstream screens not in this repo (Data Connect, web) are not renamed.

## Tasks

- [x] T1. Inventory every financial term in English, Spanish, Portuguese
      and Swahili (table above).
- [ ] T2. Get the requested words from the product owner (or approval of
      the proposed mapping).
- [ ] T3. Change the strings in `values`, `values-es`, `values-pt`,
      `values-sw`.
- [ ] T4. `FinancialTermsTest`: the sales total is never labelled
      profit; expenses use one word; screen and email use the same
      net-profit label; every language has the new text.
- [ ] T5. `StringResourcesTest` and `assembleDebug` pass.
- [ ] T6. Verify on the emulator in English and Spanish: add a sale of
      500 and an expense of 450, see Revenue 500, Expenses 450, Net Profit
      50.

## Logical review

### Pass 1

| # | Mismatch found | Fix |
|---|---|---|
| 1 | The definition of done names "requested words", but no list was given. | T2 asks the product owner; the inventory and a proposed mapping are ready so the change is quick once answered. |
| 2 | "Accurate" needs a reference. Profit on the card is the sales total, which is not accurate in any accounting sense. | Terms table defines each number by its formula, and the mapping follows those definitions. |
| 3 | Renaming in English only breaks story 02. | All four languages in T3; `StringResourcesTest` covers missing keys. |

### Pass 2

| # | Mismatch found | Fix |
|---|---|---|
| 4 | Changing stored `Sale` / `Expense` values to match new words would break old entries and filters. | Only display strings change (What is stored). |
| 5 | Card title "Revenue" over badge "Income" says the same thing twice; "Expenses" over "Expenses" would too. | Badges become plain-language "Money in" / "Money out". |
| 6 | Screen says "Net Benefit", email says "Net". | Both become "Net Profit" (How it works 1). |

### Pass 3

No mismatches found. User story → T1, T3, T6. Definition of done → T2,
T3, T4.

## Verification (T6)

To be filled in after the emulator run.
