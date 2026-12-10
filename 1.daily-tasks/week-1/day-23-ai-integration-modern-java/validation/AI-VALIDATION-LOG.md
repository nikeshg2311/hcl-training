# Day 23 – AI Validation Log

## Overview

- AI Tool: GitHub Copilot Chat
- IDE: Visual Studio Code
- Java Version: Java 21
- Database: MySQL 8.0
- Objective: Generate, inspect, test and validate AI-generated Java streams and SQL queries against independently calculated expected results.

## Daily Hands-on – Java Stream Validation

### Pipeline 1 – Filter Eligible Students

**Requirement:** Retrieve all students who scored 50 marks or above using Java Stream API without modifying the original list.

**AI-generated pipeline:**

```java
List<Student> eligibleStudents = students.stream()
        .filter(student -> student.marks() >= 50)
        .toList();
```

**Expected results:**

- Total students: 10
- Eligible students: 8
- Ineligible students: 2
- Expected IDs: [101, 102, 104, 105, 106, 108, 109, 110]

**Actual results:**

- Eligible students: 8
- Actual IDs: [101, 102, 104, 105, 106, 108, 109, 110]

**Validation results:**

| Test | Result |
|---|---|
| Count validation | PASS |
| Record ID validation | PASS |
| Boundary condition validation | PASS |
| Original list validation | PASS |
| Collector inspection | PASS |
| Side effect inspection | PASS |

**Errors identified:** None in the generated stream pipeline.

**Correction required:** No.

**Implementation notes:** The original AI-generated response was preserved separately. Printing statements were reconstructed and independent validation checks were added to StreamValidation.java.

**Final status:** PASS

**Evidence:**

- 01-ai-stream-generation.png
- 02-ai-stream-1-validation.png

**Learning outcome:** AI-generated code must be validated against known results even when the code appears logically correct. Boundary conditions such as exactly 50 marks must be tested explicitly.

---

### Pipeline 2 – Department-wise Average Marks

**Requirement:** Group students by department and calculate their average marks using Java Stream API. Return the results as Map<String, Double> without modifying the original list.

**AI-generated pipeline:**

```java
Map<String, Double> averageMarksByDepartment = students.stream()
        .collect(Collectors.groupingBy(
                Student::department,
                Collectors.averagingInt(Student::marks)
        ));
```

**Manually calculated expected results:**

| Department | Student Count | Total Marks | Average |
|---|---:|---:|---:|
| IT | 4 | 245 | 61.25 |
| CSE | 3 | 258 | 86.00 |
| ECE | 3 | 157 | 52.33 |

**Actual results:**

| Department | Expected Average | Actual Average | Status |
|---|---:|---:|---|
| IT | 61.25 | 61.25 | PASS |
| CSE | 86.00 | 86.00 | PASS |
| ECE | 52.33 | 52.33 | PASS |

**Validation results:**

| Test | Result |
|---|---|
| Grouping field inspection | PASS |
| Collector inspection | PASS |
| Department count validation | PASS |
| Average marks validation | PASS |
| Original list validation | PASS |
| Side effect inspection | PASS |

**Errors identified:** None.

**Correction required:** No.

**Implementation notes:** The original AI-generated pipeline was retained. Independent validation logic was added in DepartmentAverageValidation.java. Floating-point tolerance of 0.000001 was used to compare expected and actual averages.

**Final status:** PASS

**Evidence:** 03-ai-stream-2-validation.png

**Learning outcome:** AI-generated aggregation pipelines must be verified against manually calculated results. Collectors.groupingBy() and Collectors.averagingInt() can be combined to perform department-wise aggregation. Map iteration order is not guaranteed.

---

### Pipeline 3 – Top-performing Students

**Requirement:** Retrieve the top three students based on marks in descending order. Students with equal marks must be sorted by ID in ascending order.

**AI-generated pipeline:**

```java
List<Student> topThreeStudents = students.stream()
        .sorted(Comparator.comparingInt(Student::marks)
                .reversed()
                .thenComparingInt(Student::id))
        .limit(3)
        .toList();
```

**Test 1 – Normal Dataset:**

| Rank | Student ID | Name | Marks |
|---|---|---|---|
| 1 | 102 | Priya | 92 |
| 2 | 108 | Sneha | 88 |
| 3 | 101 | Arun | 85 |

- Expected IDs: [102, 108, 101]
- Actual IDs: [102, 108, 101]
- Result: PASS

**Test 2 – Tie-breaking Dataset:**

A separate dataset containing equal marks was prepared to verify ascending ID ordering and tie-breaking at the third-place cutoff.

| Rank | Student ID | Name | Marks |
|---|---|---|---|
| 1 | 201 | Akash | 95 |
| 2 | 205 | Ravi | 95 |
| 3 | 202 | Pooja | 90 |

- Expected IDs: [201, 205, 202]
- Actual IDs: [201, 205, 202]
- Result: PASS

**Validation results:**

| Test | Result |
|---|---|
| Descending marks sorting | PASS |
| Ascending ID tie-breaking | PASS |
| Top three count validation | PASS |
| Ranking validation | PASS |
| Original list validation | PASS |
| Collector inspection | PASS |
| Side effect inspection | PASS |

**Errors identified:** None.

**Correction required:** No.

**Implementation notes:** The original AI-generated pipeline was retained inside a reusable method in TopStudentsValidation.java. Independent validation logic and a separate tie-breaking dataset were added.

**Final status:** PASS

**Evidence:** 04-ai-stream-3-validation.png

**Learning outcome:** Sorting pipelines must be tested against normal datasets and boundary cases. Comparator.reversed() and thenComparingInt() can be combined to implement deterministic multi-field sorting.

---

### Daily Java Stream Validation Summary

| Pipeline | Expected Result | Actual Result | Correction Required | Status |
|---|---|---|---|---|
| Eligible students | 8 students | 8 students | No | PASS |
| Department averages | 3 departments | 3 departments | No | PASS |
| Top-performing students | Correct top 3 and tie-breaking | Matched | No | PASS |

All three AI-generated Java stream pipelines were successfully validated against independently calculated expected results. No logical corrections were necessary.

---

## Daily Hands-on – SQL Report Validation

### Report 1 – Customers Without Orders

**Requirement:** Retrieve customers who have never placed an order, regardless of order status. Display customer ID, name and city without duplicate records.

**AI-generated SQL:**

```sql
SELECT c.customer_id, c.customer_name, c.city
FROM hcl_day20_ecommerce_db.customers AS c
WHERE NOT EXISTS (
    SELECT 1
    FROM hcl_day20_ecommerce_db.orders AS o
    WHERE o.customer_id = c.customer_id
)
ORDER BY c.customer_id ASC;
```

**Expected results:**

- Expected row count: 2
- Expected customers: Ajay and Kavya
- Expected duplicate records: 0

**Actual results:**

| Customer ID | Customer Name | City |
|---|---|---|
| 9 | Ajay | Salem |
| 10 | Kavya | Trichy |

**Validation results:**

| Test | Result |
|---|---|
| Table and column inspection | PASS |
| Customer matching logic | PASS |
| Row count validation | PASS |
| Customer name validation | PASS |
| Unique customer validation | PASS |
| Ascending ID sorting | PASS |
| Read-only query inspection | PASS |

**Independent verification:** An alternative LEFT JOIN with GROUP BY and HAVING was executed and returned two rows. Automated validation confirmed the expected customer names, row count and unique customer count.

**Errors identified:** None.

**Correction required:** No.

**Implementation notes:** Copilot generated a correlated NOT EXISTS subquery instead of LEFT JOIN. Both approaches are valid for identifying customers without orders. Independent verification and automated validation queries were added to sql-report-validation.sql.

**Final status:** PASS

**Evidence:**

- 05-ai-sql-generation.png
- 06-ai-sql-1-validation.png

**Learning outcome:** AI-generated SQL should be evaluated based on correctness rather than whether it matches a particular implementation approach. NOT EXISTS is a valid alternative to LEFT JOIN with IS NULL for identifying unmatched records.

---

### Report 2 – Category-wise Completed Sales Revenue

**Requirement:** Calculate category-wise sales revenue, distinct order count and total quantity for completed orders. Use the historical transaction price and return one row per qualifying category.

**AI-generated SQL:**

```sql
SELECT
    c.category_id,
    c.category_name,
    COUNT(DISTINCT o.order_id) AS total_orders,
    SUM(oi.quantity) AS total_quantity,
    SUM(oi.quantity * oi.unit_price) AS total_revenue
FROM hcl_day20_ecommerce_db.categories AS c
JOIN hcl_day20_ecommerce_db.products AS p
    ON p.category_id = c.category_id
JOIN hcl_day20_ecommerce_db.order_items AS oi
    ON oi.product_id = p.product_id
JOIN hcl_day20_ecommerce_db.orders AS o
    ON o.order_id = oi.order_id
WHERE o.status = 'COMPLETED'
GROUP BY c.category_id, c.category_name
ORDER BY total_revenue DESC, c.category_id ASC;
```

**Expected and actual results:**

| Category | Expected Orders | Actual Orders | Expected Quantity | Actual Quantity | Expected Revenue | Actual Revenue | Status |
|---|---:|---:|---:|---:|---:|---:|---|
| Electronics | 4 | 4 | 8 | 8 | 102500 | 102500 | PASS |
| Home Appliances | 3 | 3 | 6 | 6 | 14100 | 14100 | PASS |
| Clothing | 3 | 3 | 9 | 9 | 10200 | 10200 | PASS |
| Books | 4 | 4 | 9 | 9 | 6000 | 6000 | PASS |
| Sports | 2 | 2 | 4 | 4 | 5200 | 5200 | PASS |

**Consolidated validation:**

| Parameter | Expected | Actual | Status |
|---|---:|---:|---|
| Category count | 5 | 5 | PASS |
| Unique categories | 5 | 5 | PASS |
| Category-wise order count | 16 | 16 | PASS |
| Total quantity | 36 | 36 | PASS |
| Total revenue | 138000 | 138000 | PASS |
| Unique completed orders | 13 | 13 | PASS |
| Completed order items | 23 | 23 | PASS |

**Code inspection:**

- Correct JOIN conditions across all four tables.
- Correct use of COUNT(DISTINCT) to avoid counting an order multiple times within a category.
- Correct use of historical unit_price instead of current product price.
- Correct WHERE filtering for completed orders.
- Correct GROUP BY and ORDER BY clauses.
- Read-only SQL query with no database modifications.

**Independent verification:** Revenue and quantity were independently calculated using the orders and order_items tables. Both totals matched the category-wise results.

**Errors identified:** None.

**Correction required:** No.

**Implementation notes:** The original Copilot query was preserved in AI-SQL-2-Original.sql. Category-level, independent base-table and consolidated validation queries were added to sql-report-validation.sql.

**Final status:** PASS on the existing test dataset.

**Evidence:** 07-ai-sql-2-validation.png

**Learning outcome:** AI-generated aggregation queries must be validated for correct join relationships, distinct counting, historical pricing, grouping and filtering. Matching overall totals alone is insufficient; individual category results must also be verified.

---

### Report 3 - Average Completed Order Value by Category

#### AI Tool
GitHub Copilot

#### Objective
Identify categories whose average completed order value
is greater than 3000.

#### AI-Generated Approach
- Used a Common Table Expression (CTE).
- Joined categories, products, order_items and orders.
- Filtered completed orders.
- Calculated category-specific totals for each order.
- Applied AVG() and HAVING to identify qualifying categories.

#### Human Review
- Verified table and column names.
- Verified JOIN conditions.
- Confirmed the use of historical unit_price.
- Confirmed correct grouping at the category-order level.
- Verified that the threshold was applied before rounding.
- Compared results with an independent calculation.

#### Validation Results
- Expected categories: 3
- Actual categories: 3
- Unique categories: 3
- Category-order count: 10
- Threshold violations: 0

| Category | Expected Average | Actual Average | Status |
|---|---:|---:|---|
| Electronics | 25625.00 | 25625.00 | PASS |
| Home Appliances | 4700.00 | 4700.00 | PASS |
| Clothing | 3400.00 | 3400.00 | PASS |

#### Review Observation
The AI-generated query sorts by the unrounded average.
This may affect tie-breaking when displayed rounded
averages are equal.

No functional correction was required for the current
dataset. The original AI-generated query was preserved.

#### Final Status
PASS

#### Technical Evidence
08-ai-sql-3-validation.png