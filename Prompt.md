# AI Collaboration Challenge - Bulk Operations Feature

## Feature Request
Add a product update feature that allows users to perform basic update actions (price updates, category changes, deletion) with appropriate confirmation responses and error handling.

## 1. AI Tool Selection

**Which AI tool would you choose and why?**

I would choose **Cursor** (with Claude Sonnet as the underlying model) for this task.
The bulk operations feature touches several files — the service, the DTO package, and the test class — and Cursor's agent mode can reason across all of them without me having to paste code in manually. I can use @ mentions to pull in the specific files I want it to look at, apply changes inline, and review diffs before accepting anything.

---

## 2. Comprehensive Prompt

**Write your complete prompt including context about the codebase architecture and any constraints:**

---

> **Context:**
> I am working on a Spring Boot 3.2.5 / Java 21 project called `productInventoryTracker`. The project uses:
> - A **`Product`** JPA entity (`@Entity`) with fields: `Long id`, `String name`, `double price`, `String category`, `boolean available`
> - A **`ProductDTO`** (plain class, no JPA annotations) with the same fields and an all-args constructor plus getters — no setters
> - A **`ProductRepository`** interface extending `JpaRepository<Product, Long>`
> - A **`ProductService`** `@Service` class that injects `ProductRepository` via constructor injection and uses a private `convertToDTO(Product)` helper that maps `Product` → `ProductDTO`
> - Currently no REST controller exists; the service is the focus
>
> **Feature to implement — Bulk Operations:**
>
> Please implement a **bulk operations** feature in the service layer that allows callers to perform the following actions on multiple products in a single call:
>
> 1. **Bulk price update** — accept a list of product IDs and a new price; update the price for each product that exists and return a summary of how many were updated vs. not found.
> 2. **Bulk category change** — accept a list of product IDs and a new category string; update the category for each matching product and return a summary.
> 3. **Bulk delete** — accept a list of product IDs; delete each product that exists and return a summary indicating which IDs were deleted and which were not found.
>
> **Requirements and constraints:**
>
> - Add a `BulkOperationResultDTO` response class (in the `dto` package) that captures: `int successCount`, `int notFoundCount`, and `List<Long> notFoundIds` — this should be an immutable value object with an all-args constructor and getters only, matching the style of `ProductDTO`.
> - Implement the three bulk methods in `ProductService`. Each method should:
    >   - Accept a `List<Long> productIds` parameter (and additional parameters as needed)
>   - Use `productRepository.findAllById(productIds)` to retrieve existing products in one query
>   - Use Java Stream API and `Optional` where appropriate
>   - Save updated entities with `productRepository.saveAll(...)` (for updates) or `productRepository.deleteAllById(...)` (for deletes)
>   - Return a `BulkOperationResultDTO` indicating success and not-found counts
> - Follow the existing code style: constructor injection, no field-level `@Autowired`, streams over loops where practical
> - Adhere to clean code principles: descriptive method and parameter names, no magic strings, single-responsibility methods
> - Do **not** add a REST controller — service layer only
> - Do **not** modify `Product`, `ProductDTO`, or `ProductRepository` unless strictly necessary
> - Validate that the new price is greater than zero; throw an `IllegalArgumentException` with a clear message if not
> - Validate that the new category is not null or blank; throw an `IllegalArgumentException` with a clear message if not
>
> **Please produce:**
> 1. The `BulkOperationResultDTO` class in `src/main/java/com/access/productInventoryTracker/dto/`
> 2. The three new methods in `ProductService`
> 3. Unit tests for all three methods in `ProductServiceTest` (following the existing Mockito + JUnit 5 pattern), covering: all products found, some not found, all not found, and invalid input (for validation cases)

---

## 3. Collaboration Approach

**How would you iterate and collaborate with the AI tool to implement this feature?**

**Step 1 — Provide context and generate first draft**

Start by opening `@ProductService.java`, `@ProductDTO.java`, `@ProductRepository.java`, and `@ProductServiceTest.java` in Cursor's context and send the prompt above. Ask the AI to generate `BulkOperationResultDTO` and the three service methods first, before touching any tests.

**Step 2 — Review and refine the DTO and service methods**

Inspect the generated `BulkOperationResultDTO` to confirm it is immutable (no setters) and matches the style of `ProductDTO`. Review each service method for:
- Correct use of `findAllById` (single DB call, not N calls in a loop)
- Proper streaming to separate found vs. not-found IDs
- Correct use of `saveAll` / `deleteAllById`
- Input validation with clear exception messages

If anything is off, send a targeted follow-up, e.g.: *"The `bulkUpdatePrice` method is making individual `findById` calls inside a loop — please refactor to use `findAllById` for a single query, then process results with streams."*

**Step 3 — Generate unit tests**

Once the service methods look correct, ask the AI to generate the unit tests. Provide `@ProductServiceTest.java` as context so it follows the same Mockito setup (e.g., `@ExtendWith(MockitoExtension.class)`, `@Mock ProductRepository`, `@InjectMocks ProductService`). Ask for tests covering:
- Happy path (all IDs found and updated/deleted)
- Partial match (some IDs not found — verify `notFoundIds` in result)
- All IDs not found (verify `successCount == 0`)
- Invalid input (price ≤ 0, blank category — verify `IllegalArgumentException`)

**Step 4 — Run tests and fix failures**

Run `mvn test` and share any failing test output back to the AI with: *"This test is failing with the following error — please fix the implementation (not the test)."* Repeat until all tests are green.

**Step 5 — Code review pass**

Do a final pass with the AI in "review" mode: *"Review the bulk operations code for clean code issues, potential NullPointerExceptions, and any deviation from the project's coding style."* Apply any worthwhile suggestions.

**Step 6 — Commit**

Once all tests pass and the code looks clean, commit with a descriptive message summarising the new feature and the `BulkOperationResultDTO` addition.
