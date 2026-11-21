# Lab 5: Navigation and Forms — PocketSpend

NUON VANNSONLENG · A2 · continues the Lab 4 app.

## Screens (Navigation 3)

| Screen | NavKey | Opens from |
| --- | --- | --- |
| Dashboard | `DashboardKey` | start screen |
| Detail | `DetailKey(expenseId)` | tap an expense row |
| Form | `FormKey(expenseId = null)` add, `FormKey(id)` edit | the + button, or Edit on Detail |

`rememberNavBackStack` keeps the back stack through a rotation, and `NavDisplay` shows the top screen.
The Detail screen slides in from the right and back out to the right. After a save or a delete
the Form or Detail screen is removed from the back stack, so Back never shows it again.

## My design choices

- **D6 Detail layout: hero amount.** A big amount on a brand-color card (with the KHR value for USD
  expenses), then one info row per field: currency, category, date and remark. Delete and Edit sit
  side by side under the rows.
- **D7 Category picker: dropdown.** A read-only field that opens a menu of my five categories.
- **D8 Save action: bottom button.** One wide Save button fixed at the bottom of the Form, above the
  keyboard. It stays gray until every field passes its rule.
- **D9 Dashboard filter: chip row.** A row of filter chips above the total: All, Food, Coffee,
  Transport, Shopping and Bills.

## Rules

- Amount more than 0 (number keyboard), KHR or USD (starts at KHR), category required, date from a
  calendar (starts today), remark at most 60 characters.
- The total is in KHR. A USD expense counts at one fixed rate, `KHR_PER_USD = 4,000`.
  The total follows the filter and counts to each new value in about half a second
  (`animateFloatAsState`). With Remove animations on, it changes at once.
