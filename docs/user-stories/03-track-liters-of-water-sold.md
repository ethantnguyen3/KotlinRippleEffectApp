# User Story 03: Track liters of water sold

## User story

> As a community user, I want to be able to track how many liters of water I
> am selling. I will be able to enter the amount of liters when I am entering
> other information about the sale like, how much did I sell it for, date,
> etc.

## Definition of done

Community members can easily document the amount of purified water they
donate, monitor their community's total contributions, and provide
organizations like Agua Viva International with measurable data on their
community impact. Make sure this new entry shows up on the Records tab
(will be changing to "Records" tab)!

## Documentation

### Terms used here

| Term | Meaning in the app |
|---|---|
| Liters | Liters of purified water handed over in one sale. A number of 0 or more, with up to two decimals shown. |
| Sale form | The **Data Entry** card on the **Report** tab: Description, Amount, and now **Liters of water sold**, then **+ Sale** / **+ Expense**. |
| Sale | An entry added with **+ Sale** (`TYPE_SALE`). Only sales carry liters. |
| Records tab | The second tab, the report list from story 01 (`DataTableScreen`). It was called **Categories** (Tabla / Makundi / Categorias) and is renamed **Records** (Registros / Rekodi / Registros) in this story, as the definition of done asks. |
| Total water sold | The sum of liters over the sales currently listed on the Records tab (after any filters). |
| Measurable data | Numbers someone outside the community can check: liters per sale and the total, in the app, in the emailed report and in its CSV attachment. |

### "Selling" and "donate"

The story says *selling*; the definition of done says *donate*. In the app
both are the same action: the community hands water over and records it as
a sale (the amount can be 0 for water given away). So liters are recorded
on sales. Expenses never carry liters.

### Problem today

A sale records only a description, an amount, the currency, the type and
the date. Nothing records how much water changed hands, so a community
cannot say how many liters it provided, and the Categories tab has no
figure an organization could use to measure impact.

The date is not typed by the user: it is set when the report is submitted
(story 01). This story keeps that.

### How it will work

1. **Entering liters.** The sale form gets a **Liters of water sold** field
   under Amount, with a number keyboard and the hint "Optional. Saved with
   sales only." A dot or a comma works as the decimal mark (`1.5` and `1,5`
   both mean one and a half liters), because the app's languages use both.
2. **Adding a sale.** On **+ Sale**, a blank field saves the sale with no
   liters. Text that is not a number of 0 or more (for example `-5` or
   `abc`) turns the field red with "Enter a number of liters (0 or more)"
   and the sale is not added until it is fixed. On **+ Expense** the field
   is ignored and cleared.
3. **Before submitting.** The **Recent Records** list shows each sale's
   liters (for example `20 L`). **Edit** puts the liters back into the
   field. The **Report** card adds a **Total water sold** row, and the
   report text saved and emailed with a submit includes it and each sale's
   liters.
4. **Saving.** Liters are stored with the rest of the entry in the
   on-device database from story 01, so they survive closing the app.
5. **Records tab** (renamed from Categories).
   - The tab label reads **Records** / **Registros** / **Rekodi** / **Registros**.
   - A **Total water sold** banner above the table shows the total liters of
     the sales listed. It follows the filters, so a date filter (for
     example *Date after 01/01/2027*) gives the liters for that period.
   - A **Liters** column shows each entry's liters, or `—` for expenses and
     for sales saved before this change.
   - The column can be sorted, and **Liters** can be filtered with equals,
     greater than and less than, like Amount.
   - **Email** includes the total and each entry's liters in the report
     text, and a **Liters** column in the CSV attachment, as a plain number
     a spreadsheet can add up.
6. **Languages.** Every new label is in English, Spanish, Portuguese and
   Swahili (story 02). The unit is written `L` in every language.

### What is stored

Table `submitted_entries` (story 01) gets one column. The database version
goes from 1 to 2.

| Column | Type | Notes |
|---|---|---|
| `liters` | REAL, may be NULL | Liters of water sold. NULL for expenses, for sales with the field left blank, and for entries saved before this change. |

Phones that already have entries are upgraded in place with
`ALTER TABLE … ADD COLUMN`, so no entry is lost. A fresh install creates
the column directly.

### Limits and assumptions

- Liters already submitted cannot be edited, as with every other field
  (story 01 has no edit or delete for submitted entries).
- Entries saved before this change show `—`; their liters were never
  recorded and are not guessed.
- The total adds liters across all currencies, since liters do not depend
  on currency.
- The optional Firebase Data Connect copy (story 01) does not send liters:
  its schema is not in this repository and adding a field the connector
  does not have would make every remote save fail. Liters are kept on the
  phone and in the emailed report. Adding `liters` to the Data Connect
  schema is a separate change.
- The rename changes only the tab label. Code names (`DataTableScreen`,
  `tab_table`) stay as they are.
- The Spanish, Portuguese and Swahili text is machine translated and needs
  native-speaker review, like story 02.

## Tasks

- [x] T1. Add `liters: Double?` to `AccountingEntry` and `SubmittedEntry`
      (default null).
- [x] T2. `LocalEntryStore`: add the `liters` column, bump the database to
      version 2, migrate version 1 with `ALTER TABLE ADD COLUMN`, and read
      and write the column (NULL when there are no liters).
- [x] T3. Add `parseLitersInput` (blank → none; dot or comma; reject
      negative, not a number, NaN and infinity), `formatLiters` (up to two
      decimals) and `totalLitersSold` (sales only).
- [x] T4. Sale form: add the **Liters of water sold** field with hint and
      error text; save liters on **+ Sale**, ignore them on **+ Expense**;
      show them in **Recent Records**; restore them on **Edit**.
- [x] T5. Report card and submitted report text: add **Total water sold**
      and each sale's liters. On submit, copy liters into each
      `SubmittedEntry` (never for expenses).
- [x] T6. Records tab: **Total water sold** banner over the filtered
      list; **Liters** column; sort and filter by liters.
- [x] T7. Email: total and liters in the report text; **Liters** column in
      the CSV.
- [x] T11. Rename the second tab from **Categories** to **Records** in all
      four languages (`tab_table`).
- [x] T8. Add the six new strings to English, Spanish, Portuguese and
      Swahili.
- [x] T9. Unit tests (`LitersTest`): parsing, formatting, total (sales
      only, follows filters), liters filter and sort. `StringResourcesTest`
      checks the new strings exist in every language.
- [x] T10. Verify on the emulator: (a) upgrade over a build with story 01
      entries, old entries still listed with `—`; (b) add a sale with
      `20` L and one with `1,5` L and an expense, submit, see 21.5 L
      total and the Liters column; (c) `-5` shows the error; (d) force-stop
      and reopen, liters still shown; (e) filter Liters > 10 and see the
      total change to 20 L; (f) switch to Spanish and see the new labels; (g) the
      second tab reads Records (Registros in Spanish).

## Logical review

Each pass compared the user story, the definition of done, the
documentation and the tasks, and fixed whatever did not line up before the
next pass.

### Pass 1

| # | Mismatch found | Fix |
|---|---|---|
| 1 | The story says *selling* and the definition of done says *donate*. Two separate fields would split one community's impact into two numbers. | Defined both as the same recorded action: liters go on sales, and water given away is a sale with amount 0 ("Selling" and "donate"). |
| 2 | The story lists *date* as something the user enters with the sale, but the app sets the date on submit and has no date field. | Kept the automatic date (Problem today); the story's "date, etc." is read as the other sale details, not a request for a new date field. |
| 3 | "Shows up on the Records tab" only said where, not how. A per-entry column alone would not let a community "monitor total contributions". | T6 adds both the column and a total banner. |
| 4 | "Measurable data" for an outside organization was not met by figures that live only on the phone. | T5 and T7 put liters and the total into the emailed report and CSV. |
| 5 | Adding a column to the story 01 database would wipe or crash existing installs if the version bump had no migration. | T2 migrates version 1 in place; entries already saved keep NULL liters. |

### Pass 2

| # | Mismatch found | Fix |
|---|---|---|
| 6 | "Easily document" fails if `1,5` (common in Spanish and Portuguese) is silently read as nothing, as Amount does today. | T3 accepts a comma; T4 shows an error instead of dropping bad input. |
| 7 | A total over every entry ever submitted cannot answer "how much this month?", which is what reports to an organization usually need. | The total follows the filters (How it works 5), checked in T9 and T10(e). |
| 8 | Liters typed and then **+ Expense** pressed would be saved on an expense and counted. | Expenses ignore the field (How it works 2, T4); `totalLitersSold` counts sales only (T3). |
| 9 | The definition of done names the tab "Categories (will be changing to Records)". It was unclear whether the rename belonged to this story. | Asked the product owner, who chose to rename now: T11 renames the tab in all four languages. |
| 10 | New labels in English only would break story 02's definition of done. | T8 adds all languages; `StringResourcesTest` fails if one is missing. |

### Pass 3

| # | Mismatch found | Fix |
|---|---|---|
| 11 | Sending liters to Data Connect would change a GraphQL mutation for a connector whose schema is not in the repository. | Left the remote copy unchanged and documented it in Limits. Liters are kept locally and in the email. |
| 12 | A CSV value like `1,250.5` would split into two columns. | The CSV writes liters as a plain number (T7). |

### Pass 4

No mismatches found. Every part of the story maps to documentation and a
task: track how many liters (T1–T3), enter with the other sale information
(T4), saved like the rest (T2). The definition of done maps as follows:
easily document (T4, How it works 1–2), monitor total contributions (T6
banner, filters), measurable data for organizations (T5, T7), shows on the
Categories / Records tab (T6, T11). T10 checks them on the emulator.

## Verification (T10)

Run on the Android emulator (Medium Phone) on commit 7147854. To test the
database upgrade, `main` (4a4e45a) was installed first and an "Old sale" of 3
was submitted. The PR build was then installed over it with `adb install -r`.

Unit tests: `LitersTest` 8 of 8 and `StringResourcesTest` 6 of 6 passed.
`assembleDebug` passed.

| Check | Result |
|---|---|
| a) Entries saved before the upgrade are still listed, with `—` under Liters | Pass |
| b) Sales with 20 and `1,5` liters show 20 L and 1.5 L; the expense ignores the 50 typed; the Report card shows 21.5 L | Pass |
| c) `-5` shows the red error and adds no sale | Pass |
| d) Records tab shows the "Total water sold: 21.5 L" banner and the Liters column | Pass |
| e) After force-stop and reopening, the liters and the total are still shown | Pass |
| f) Filter Liters > 10 changes the banner to 20 L | Pass |
| g) Spanish labels: Litros, Total de agua vendida, Litros de agua vendidos | Pass |
| Tab reads Records (English) and Registros (Spanish) | Pass |

Definition of done: met. No text was cut off and no fields overlapped. On a
phone, the Liters column starts off-screen, so you swipe the table to see
it. The banner is always visible. Screenshots are on the test PC in
`Pictures\story03-screens\`. The translations still need a native
speaker's review.
