# Analytics and insights

Dashboard values are database queries exposed by the Spring Boot API. They are not fixed UI constants. Charts render the returned rows; after a financial write the UI requests fresh API data. INR is the presentation currency for this fictional exercise.

## Measures

- Customer and account counts; active/non-active account counts.
- Total recorded deposits and withdrawals, transaction count, average current account balance, and active-loan outstanding principal.
- Monthly incoming/outgoing ledger values; account mix and mean balance; loan count and outstanding amount by type.
- Customer growth can be inspected with `analytics_queries.sql` using `created_at`; customer activity, multiple account ownership, inactive accounts, and high balances are available through `/api/analytics/insights`.

## SQL-derived insight cards

1. **Multiple-account ownership:** a `GROUP BY` and `HAVING COUNT(*) > 1` identifies customers with more than one account. It describes product usage, not wealth or financial access by itself.
2. **Inactive or frozen accounts:** a status filter lists non-active products for review. Status is not evidence that a customer is inactive.
3. **Peak recorded month:** the monthly view ranks months by count of ledger rows. The sample dates are synthetic and do not establish a real seasonal pattern.
4. **Loan mix:** grouped loan counts and mean principal identify the most represented product in the current records. A 15-loan sample is not population demand.
5. **Balances above the sample average:** a scalar subquery compares balances to the live mean and returns up to five rows. A high balance is not a risk or suitability judgment.

For each card, the page displays actual row labels/values returned by its SQL endpoint. “No matching rows” is a valid result, not a generated insight.

## Societal impact and sustainability

- **Financial inclusion:** city and account distribution can guide a real study of access when joined to reliable population data. This demonstration has no population denominator, income, or demographic group data, so it cannot claim an underserved population has been found.
- **Digital adoption:** event trends can inform transaction activity discussions. There is no channel attribute (mobile, web, branch, ATM) in the schema, so digital adoption cannot be quantified here.
- **Financial awareness:** balance and account-product summaries can support classroom discussion of saving and spending. They are not financial advice and all records are fictional.
- **Responsible lending:** product mix and outstanding balances illustrate portfolio reporting. The small synthetic payment sample cannot support borrower scoring, repayment rate, or default prediction.
- **Paperless processes:** a queryable electronic ledger can reduce dependence on repeated paper records. The project contains no paper-use, energy, or emissions measurements, so it makes no quantified environmental claim.
- **Resource efficiency:** normalized customer and branch details avoid repeated copies of those facts. Operational time or resource savings are not measured.

The dashboard uses these caveats alongside the observed SQL values so sample observations are not presented as societal facts.
