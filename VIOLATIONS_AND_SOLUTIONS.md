# 🚨 SOLID Violations & Solutions - Detailed Breakdown

This document explains every violation found in the project, what makes it a violation, and how it was solved.

---

## Table of Contents

1. [SRP Violation](#1-srp-violation--single-responsibility-principle)
2. [OCP Violation](#2-ocp-violation--openclosed-principle)
3. [LSP Violation](#3-lsp-violation--liskov-substitution-principle)
4. [ISP Violation](#4-isp-violation--interface-segregation-principle)
5. [DIP Violation](#5-dip-violation--dependency-inversion-principle)

---

---

## 1. SRP Violation 🔴 Single Responsibility Principle

### 📍 Location
`src/main/java/com/example/principle1_srp/violation/MonolithicCheckout.java`

### ❌ What Was The Violation?

The `MonolithicCheckout` class had **7 different responsibilities**:

```java
public class MonolithicCheckout {
    // RESPONSIBILITY 1: Calculate pricing (with taxes)
    public Money calculatePrice(Cart cart, String taxRegion) { ... }
    
    // RESPONSIBILITY 2: Apply discounts
    public Money applyDiscounts(Money subtotal, String customerType) { ... }
    
    // RESPONSIBILITY 3: Process payments
    public boolean processPayment(String cardToken, Money amount) { ... }
    
    // RESPONSIBILITY 4: Reserve inventory
    public void reserveInventory(Cart cart) { ... }
    
    // RESPONSIBILITY 5: Save order to database
    public void saveOrderToDB(Order order) { ... }
    
    // RESPONSIBILITY 6: Send receipts
    public void sendReceipt(Order order, String email) { ... }
    
    // RESPONSIBILITY 7: Notify warehouse
    public void notifyWarehouse(Order order) { ... }
}
```

### 🚨 Why Is This A Problem?

**7 Reasons To Change This Class:**

1. Tax calculation logic changes → Modify this class
2. Discount strategy changes → Modify this class
3. Payment processor changes → Modify this class
4. Inventory system changes → Modify this class
5. Database schema changes → Modify this class
6. Receipt format changes → Modify this class
7. Warehouse notification changes → Modify this class

**Real-World Problems:**

```
❌ Hard to test: Need to mock ALL 7 responsibilities to test one
❌ Hard to reuse: Can't use price calculation without payment logic
❌ Hard to maintain: Changes in one area break unrelated functionality
❌ Hard to understand: Class does TOO MUCH, 500+ lines
❌ Hard to debug: Which responsibility caused the bug?
❌ Single purpose violated: Should have ONE job
```

### ✅ How Was It Solved?

**Split into 6 Focused Services + 6 Interfaces:**

#### Service 1: QuoteService
**Job**: ONLY calculate prices (with taxes and discounts)

```java
// BEFORE: MonolithicCheckout does pricing + taxes + discounts + payment + inventory + db + receipts + warehouse
// AFTER: QuoteService does ONLY pricing
public class QuoteService {
    private final TaxCalculator taxCalculator;
    private final DiscountCalculator discountCalculator;
    
    public Money calculateFinalPrice(Cart cart) {
        Money subtotal = cart.getSubtotal();
        Money withTax = taxCalculator.calculate(subtotal);
        Money withDiscount = discountCalculator.apply(withTax);
        return withDiscount;
    }
}
```

**Reason to change**: Only if price calculation logic changes

#### Service 2: CheckoutService
**Job**: ONLY orchestrate checkout steps (delegates to other services)

```java
public class CheckoutService {
    private final QuoteService quoteService;
    private final PaymentProcessor paymentProcessor;
    private final InventoryService inventoryService;
    private final OrderRepository orderRepository;
    private final ReceiptSender receiptSender;
    
    public Order checkout(Cart cart, String cardToken) {
        // Step 1: Calculate price (QuoteService's job)
        Money finalPrice = quoteService.calculateFinalPrice(cart);
        
        // Step 2: Process payment (PaymentProcessor's job)
        PaymentResult result = paymentProcessor.charge(order.getId(), finalPrice);
        
        // Step 3: Reserve inventory (InventoryService's job)
        inventoryService.reserve(cart);
        
        // Step 4: Save order (OrderRepository's job)
        orderRepository.save(order);
        
        // Step 5: Send receipt (ReceiptSender's job)
        receiptSender.send(order);
        
        return order;
    }
}
```

**Reason to change**: Only if checkout orchestration logic changes

#### Service 3: OrderFactory
**Job**: ONLY create Order objects

```java
public class OrderFactory {
    public Order createOrder(Cart cart, Money finalPrice) {
        return new Order(
            UUID.randomUUID().toString(),
            cart.getLines(),
            finalPrice,
            OrderStatus.PENDING
        );
    }
}
```

**Reason to change**: Only if how Orders are created changes

#### Interface 4: TaxCalculator
**Job**: ONLY tax calculation strategy

```java
public interface TaxCalculator {
    Money calculate(Money subtotal);
}
```

**Who implements it?**
- `FlatTaxCalculator` (10% tax)
- `NoTaxCalculator` (0% tax)

#### Interface 5: DiscountPolicies
**Job**: ONLY discount calculation strategy

```java
public interface DiscountPolicy {
    Money apply(Money originalPrice);
}
```

**Who implements it?**
- `NoDiscount` (no discount)
- `PercentageOff` (% discount)
- `Buy2Get1Cheapest` (special promotion)

#### Interface 6: PaymentProcessor
**Job**: ONLY payment processing

```java
public interface PaymentProcessor {
    PaymentResult charge(String orderId, Money amount);
}
```

**Who implements it?**
- `StripePaymentProcessor`
- `PayPalPaymentProcessor`

#### Interface 7: InventoryService
**Job**: ONLY inventory management

```java
public interface InventoryService {
    void reserve(Cart cart);
}
```

#### Interface 8: OrderRepository
**Job**: ONLY order persistence

```java
public interface OrderRepository {
    void save(Order order);
    Order find(String orderId);
}
```

#### Interface 9: ReceiptSender
**Job**: ONLY receipt delivery

```java
public interface ReceiptSender {
    void send(Order order);
}
```

### 📊 Comparison Table

| Aspect | VIOLATION | SOLUTION |
|--------|-----------|----------|
| **Classes** | 1 giant class | 9 focused classes |
| **Responsibilities** | 7 | 1 each |
| **Lines of Code** | 500+ | 50-100 each |
| **Testability** | 😞 Hard | 😊 Easy |
| **Reusability** | 😞 Can't reuse pricing without payment | 😊 Reuse any component |
| **Maintainability** | 😞 Change = Risk | 😊 Change = Safe |
| **Debuggability** | 😞 Which part broke? | 😊 Know exactly which |

### 🎯 Before & After Code

**BEFORE (Violation):**
```java
// Hard to test - needs real payment processor
MonolithicCheckout checkout = new MonolithicCheckout();
Money price = checkout.calculatePrice(cart, "NYC");
// But this also triggers: tax logic, discount logic, payment prep, etc.
// Impossible to test just pricing!
```

**AFTER (Solution):**
```java
// Easy to test - inject mock tax calculator
TaxCalculator mockTax = (subtotal) -> subtotal.multiply(1.10);
DiscountPolicy noDiscount = new NoDiscount();
QuoteService quoteService = new QuoteService(mockTax, noDiscount);
Money price = quoteService.calculateFinalPrice(cart);
// Tests ONLY price calculation, nothing else!
```

---

---

## 2. OCP Violation 🔴 Open/Closed Principle

### 📍 Location
`src/main/java/com/example/principle2_ocp/violation/MonolithicDiscountCalculator.java`

### ❌ What Was The Violation?

The `MonolithicDiscountCalculator` class was **not open for extension** - you had to modify it to add new discount types.

```java
public class MonolithicDiscountCalculator {
    public Money apply(Money price, String discountType) {
        if (discountType.equals("PERCENTAGE_OFF")) {
            return price.multiply(0.9);  // 10% off
        } 
        else if (discountType.equals("BUY_2_GET_1")) {
            // complex logic to find cheapest item...
            return price.multiply(0.67);
        }
        else if (discountType.equals("FLAT_AMOUNT")) {
            return price.subtract(Money.of(5));
        }
        else if (discountType.equals("BULK_DISCOUNT")) {
            return price.multiply(0.85);
        }
        else if (discountType.equals("SEASONAL")) {
            return price.multiply(0.75);
        }
        else if (discountType.equals("VIP")) {
            return price.multiply(0.80);
        }
        else if (discountType.equals("LOYALTY")) {
            return price.multiply(0.88);
        }
        else if (discountType.equals("STUDENT")) {
            return price.multiply(0.92);
        }
        // ... 3 more discount types ...
        else {
            return price;
        }
    }
}
```

### 🚨 Why Is This A Problem?

**Every new discount type requires editing existing code:**

```
✗ Want to add REFERRAL discount? → Edit this class + test this class + risk breaking other types
✗ Want to add FLASH_SALE discount? → Edit this class + test this class + risk breaking other types
✗ Want to remove VIP discount? → Edit this class + test this class + risk breaking other types
✗ Want to modify PERCENTAGE_OFF logic? → Edit this class + test this class + risk breaking other types
```

**Violations of OCP:**
- ❌ Not "Closed for modification": Every new discount requires editing
- ❌ Not "Open for extension": Can't add new discount without changing existing code
- ❌ Massive if-else chain: 11+ branches, each a potential bug
- ❌ Hard to test: Testing new discount means re-testing all 11+ existing ones
- ❌ Single Responsibility: Class decides which discount AND applies logic
- ❌ Tight coupling: All discount types coupled to this calculator

### ✅ How Was It Solved?

**Strategy: Use Strategy Pattern + Composition**

#### Step 1: Create Strategy Interface (Extension Point)

```java
public interface DiscountPolicy {
    Money apply(Money originalPrice);
}
```

**This is the extension point - you can add new implementations without touching existing code.**

#### Step 2: Implement Each Discount as Separate Class

```java
// DISCOUNT 1: No discount
public class NoDiscount implements DiscountPolicy {
    @Override
    public Money apply(Money originalPrice) {
        return originalPrice;
    }
}

// DISCOUNT 2: Percentage off
public class PercentageOff implements DiscountPolicy {
    private final double percentage;
    
    public PercentageOff(double percentage) {
        this.percentage = percentage;
    }
    
    @Override
    public Money apply(Money originalPrice) {
        return originalPrice.multiply(1 - percentage);
    }
}

// DISCOUNT 3: Buy 2 Get 1 Cheapest Free
public class Buy2Get1Cheapest implements DiscountPolicy {
    @Override
    public Money apply(Money originalPrice) {
        // Complex logic here...
        return discountedPrice;
    }
}
```

#### Step 3: Composite Calculator (NEVER CHANGES)

```java
public class CompositeDiscountCalculator {
    private final List<DiscountPolicy> policies;
    
    public CompositeDiscountCalculator(List<DiscountPolicy> policies) {
        this.policies = policies;
    }
    
    public Money apply(Money originalPrice) {
        Money result = originalPrice;
        for (DiscountPolicy policy : policies) {
            result = policy.apply(result);
        }
        return result;
    }
}
```

**This class NEVER CHANGES. It's closed for modification.**

#### Step 4: Use Without Modifying Anything

```java
// Configuration: Stripe with 10% + Buy2Get1 discounts
List<DiscountPolicy> policies = Arrays.asList(
    new PercentageOff(0.10),
    new Buy2Get1Cheapest()
);
CompositeDiscountCalculator calculator = new CompositeDiscountCalculator(policies);

// Use it:
Money discounted = calculator.apply(Money.of(100));
// Result: Apply 10% off, then apply Buy2Get1, both without touching the code!
```

#### Step 5: Add NEW Discount Type (NO EXISTING CODE CHANGES!)

```java
// DISCOUNT 4: Flat amount off (NEW - added without touching existing code)
public class FlatAmountOff implements DiscountPolicy {
    private final Money flatAmount;
    
    public FlatAmountOff(Money flatAmount) {
        this.flatAmount = flatAmount;
    }
    
    @Override
    public Money apply(Money originalPrice) {
        return originalPrice.subtract(flatAmount);
    }
}

// Use it immediately:
List<DiscountPolicy> policies = Arrays.asList(
    new PercentageOff(0.10),
    new FlatAmountOff(Money.of(5))  // NEW - no code changes needed!
);
```

### 📊 Comparison Table

| Aspect | VIOLATION | SOLUTION |
|--------|-----------|----------|
| **How to add discount** | Edit existing class | Create new class |
| **Risk of breaking code** | ❌ High | ✅ None |
| **Tests affected** | ❌ All tests | ✅ Only new test |
| **Code changes needed** | ❌ Existing code | ✅ Zero |
| **Scalability** | ❌ Linear growth of complexity | ✅ Constant complexity |
| **Reusability** | ❌ Tied to calculator | ✅ Can use anywhere |

### 🎯 Before & After Code

**BEFORE (Violation):**
```java
// Need new discount? Edit MonolithicDiscountCalculator!
public class MonolithicDiscountCalculator {
    public Money apply(Money price, String discountType) {
        if (discountType.equals("NEW_TYPE")) {  // ADD HERE
            // ...
        }
        // ... and test all 11+ existing types again!
    }
}

// RISKY TEST:
@Test
public void testAllDiscounts() {
    // If we add new discount, must re-test everything:
    assertPercentageOff();      // Could this break? Need to check
    assertBuy2Get1();           // Could this break? Need to check
    assertFlat();               // Could this break? Need to check
    assertSeasonal();           // Could this break? Need to check
    // ... 11 more tests ...
    assertNewDiscount();        // Only new test
}
```

**AFTER (Solution):**
```java
// Need new discount? Just create new class - NO edits!
public class MyNewDiscount implements DiscountPolicy {
    @Override
    public Money apply(Money originalPrice) {
        // Your logic here
    }
}

// SAFE TEST:
@Test
public void testMyNewDiscount() {
    DiscountPolicy policy = new MyNewDiscount();
    // Test ONLY this one - no risk to others!
    Money result = policy.apply(Money.of(100));
}

// Use immediately:
policies.add(new MyNewDiscount());  // DONE!
```

---

---

## 3. LSP Violation 🔴 Liskov Substitution Principle

### 📍 Location
`src/main/java/com/example/principle3_lsp/violation/DelayedPaymentProcessor.java`

### ❌ What Was The Violation?

The `DelayedPaymentProcessor` **violated the contract** of `PaymentProcessor`:

```java
// CONTRACT: PaymentProcessor.charge() charges immediately and returns result
public interface PaymentProcessor {
    PaymentResult charge(String orderId, Money amount);
}

// VIOLATION: DelayedPaymentProcessor breaks the contract!
public class DelayedPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentResult charge(String orderId, Money amount) {
        // Returns success IMMEDIATELY
        return PaymentResult.success(orderId);
        
        // But ACTUALLY charges LATER (in background thread)
        // This violates the contract!
    }
}
```

### 🚨 Why Is This A Problem?

**The interface says: "I will charge immediately and tell you the result"**

```java
// Client code expects:
PaymentProcessor processor = new StripePaymentProcessor();
PaymentResult result = processor.charge("order-123", Money.of(100));
if (result.isSuccess()) {
    // TRUST: Money was charged RIGHT NOW
    inventoryService.reserve(cart);  // Safe to reserve inventory
    orderRepository.save(order);      // Safe to save order
}

// But with DelayedPaymentProcessor:
PaymentProcessor processor = new DelayedPaymentProcessor();
PaymentResult result = processor.charge("order-123", Money.of(100));
if (result.isSuccess()) {
    // PROBLEM: Money will charge LATER, not now!
    // What if we reserve inventory but payment fails?
    inventoryService.reserve(cart);  // WRONG - payment not charged yet!
    orderRepository.save(order);      // WRONG - might fail later!
}
```

**Real Consequences:**

```
❌ Inventory reserved but payment fails → Inventory wasted
❌ Order saved but payment fails → Orphaned order in database
❌ Receipt sent but payment fails → Customer confused
❌ Charge succeeds but too late → Async failure not handled
❌ No one can trust charge() result → System breaks
```

**Why Is This Liskov Substitution Violation?**

LSP says: **Subclasses must be substitutable for their parent without breaking code.**

```
✗ StripePaymentProcessor: charge() returns immediately, can trust result
✗ DelayedPaymentProcessor: charge() returns immediately, BUT charges later
✗ NOT substitutable: Code works with Stripe but BREAKS with Delayed
```

### ✅ How Was It Solved?

**Solution: Make ALL implementations idempotent and synchronous**

#### Correct Implementation 1: StripePaymentProcessor

```java
public class StripePaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentResult charge(String orderId, Money amount) {
        // Charge IMMEDIATELY (synchronous)
        StripeClient client = new StripeClient();
        
        try {
            StripePaymentResponse response = client.chargeCard(
                orderId,
                amount.toStripeFormat()
            );
            
            // Return result IMMEDIATELY
            return PaymentResult.success(
                orderId,
                response.getTransactionId()
            );
        } catch (StripeException e) {
            return PaymentResult.failure(
                orderId,
                e.getMessage()
            );
        }
    }
}
```

**Key: Charges immediately, returns result immediately**

#### Correct Implementation 2: PayPalPaymentProcessor

```java
public class PayPalPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentResult charge(String orderId, Money amount) {
        // Charge IMMEDIATELY (synchronous)
        PayPalClient client = new PayPalClient();
        
        try {
            PayPalPaymentResponse response = client.executePayment(
                orderId,
                amount.toPayPalFormat()
            );
            
            // Return result IMMEDIATELY
            return PaymentResult.success(
                orderId,
                response.getPaymentId()
            );
        } catch (PayPalException e) {
            return PaymentResult.failure(
                orderId,
                e.getMessage()
            );
        }
    }
}
```

**Key: Charges immediately, returns result immediately**

#### Correct Implementation 3: GiftCardPaymentProcessor

```java
public class GiftCardPaymentProcessor implements PaymentProcessor {
    private final Map<String, Money> giftCards;
    
    @Override
    public PaymentResult charge(String orderId, Money amount) {
        // Charge IMMEDIATELY from gift card balance
        Money balance = giftCards.getOrDefault("customer-123", Money.of(0));
        
        if (balance.isGreaterOrEqual(amount)) {
            // Deduct from balance IMMEDIATELY
            giftCards.put("customer-123", balance.subtract(amount));
            
            // Return success IMMEDIATELY
            return PaymentResult.success(orderId, "GC-" + orderId);
        } else {
            // Return failure IMMEDIATELY
            return PaymentResult.failure(
                orderId,
                "Insufficient gift card balance"
            );
        }
    }
}
```

**Key: Charges immediately, returns result immediately**

#### Property: Idempotency (Critical for LSP)

All implementations have a key property: **calling charge twice with the same orderId returns the same result**

```java
PaymentProcessor processor = new StripePaymentProcessor();

// First call
PaymentResult result1 = processor.charge("order-123", Money.of(100));
// Result: success, charged $100, got transaction ID

// Second call (same orderId)
PaymentResult result2 = processor.charge("order-123", Money.of(100));
// Result: success, charged $0 more (already charged), same transaction ID

// Why? Because Stripe knows order-123 already charged
// ✅ Idempotent - safe to call multiple times
```

**This makes all implementations truly substitutable:**

```java
// Client code - works with ANY implementation
PaymentProcessor processor = /* could be Stripe, PayPal, or GiftCard */;
PaymentResult result = processor.charge(orderId, amount);

if (result.isSuccess()) {
    // SAFE: Can trust that payment succeeded or failed RIGHT NOW
    inventory.reserve(cart);
    orderRepo.save(order);
    receiptSender.send(order);
}
```

### 📊 Comparison Table

| Aspect | VIOLATION | SOLUTION |
|--------|-----------|----------|
| **When charged?** | ❌ Later (async) | ✅ Immediately (sync) |
| **When result returns?** | Immediately | Immediately |
| **Contract respected?** | ❌ No | ✅ Yes |
| **Idempotent?** | ❌ No (charge twice = charge twice) | ✅ Yes (charge twice = charge once) |
| **Substitutable?** | ❌ No (breaks other code) | ✅ Yes (can swap any) |
| **Trust result?** | ❌ No (charge might fail later) | ✅ Yes (know immediately) |

### 🎯 Before & After Code

**BEFORE (Violation):**
```java
// Seems fine - returns success
PaymentResult result = delayedProcessor.charge("order-123", Money.of(100));
if (result.isSuccess()) {
    inventory.reserve(cart);           // WRONG: Payment not charged yet!
    orderRepo.save(order);             // WRONG: Payment might fail!
    receiptSender.send(order);         // WRONG: Customer never gets charged!
}

// 5 seconds later...
// Payment actually processes and FAILS
// But we already reserved inventory and saved order
// 😞 Broken system
```

**AFTER (Solution):**
```java
// Works with ANY processor - all charge immediately and synchronously
PaymentProcessor processor = /* Stripe, PayPal, or GiftCard */;
PaymentResult result = processor.charge("order-123", Money.of(100));

if (result.isSuccess()) {
    // SAFE: Payment definitely charged right now
    inventory.reserve(cart);           // ✅ Safe
    orderRepo.save(order);             // ✅ Safe
    receiptSender.send(order);         // ✅ Safe
} else {
    // SAFE: Payment definitely failed right now
    logger.error("Payment failed: " + result.getError());
}

// System is consistent - no surprises
```

---

---

## 4. ISP Violation 🔴 Interface Segregation Principle

### 📍 Location
`src/main/java/com/example/principle4_isp/violation/CheckoutGateway.java`

### ❌ What Was The Violation?

The `CheckoutGateway` interface had **11 methods that do completely different things**:

```java
public interface CheckoutGateway {
    // PAYMENT: 1 method
    PaymentResult processPayment(Money amount, String cardToken);
    
    // INVENTORY: 3 methods
    void reserveInventory(String productId, int quantity);
    void releaseInventory(String productId, int quantity);
    boolean hasInventory(String productId, int quantity);
    
    // ORDERS: 3 methods
    void saveOrder(Order order);
    Order findOrder(String orderId);
    void deleteOrder(String orderId);
    
    // RECEIPTS: 3 methods
    void sendEmailReceipt(Order order, String email);
    void sendSmsReceipt(Order order, String phone);
    void sendReceiptToPrinter(Order order);
    
    // WAREHOUSE: 2 methods
    void notifyWarehouse(Order order);
    void notifyCustomer(Order order);
}
```

### 🚨 Why Is This A Problem?

**Imagine implementing this for testing:**

```java
public class FakeCheckoutGateway implements CheckoutGateway {
    // I only want to test PAYMENT, but I must implement ALL 11 methods!
    
    @Override
    public PaymentResult processPayment(Money amount, String cardToken) {
        return PaymentResult.success("fake-123");  // What I actually need
    }
    
    // ... forced to implement 10 more methods I don't use ...
    
    @Override
    public void reserveInventory(String productId, int quantity) {
        // Unused - but forced to implement
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void releaseInventory(String productId, int quantity) {
        // Unused - but forced to implement
        throw new UnsupportedOperationException();
    }
    
    @Override
    public boolean hasInventory(String productId, int quantity) {
        // Unused - but forced to implement
        throw new UnsupportedOperationException();
    }
    
    // ... 7 more unused methods ...
}
```

**Problems:**

```
❌ Fat interface: 11 unrelated methods in one interface
❌ Unused methods: Implement methods you don't need
❌ Tight coupling: Depend on 11 things when you need 1
❌ Hard to test: Mock 11 methods to test 1 feature
❌ Hard to understand: What does this interface do? Everything!
❌ Hard to maintain: Change one method = check all 11 implementations
❌ Violation of ISP: Should depend on methods you actually USE
```

### ✅ How Was It Solved?

**Strategy: Split into 4 Focused Interfaces**

#### Interface 1: PaymentProcessor

**Job: ONLY payment processing**

```java
public interface PaymentProcessor {
    PaymentResult charge(String orderId, Money amount);
}
```

**Who uses this?** Only code that needs to process payments

```java
public class CheckoutService {
    private final PaymentProcessor paymentProcessor;
    
    public Order checkout(Cart cart, String cardToken) {
        PaymentResult result = paymentProcessor.charge(order.getId(), price);
        // ONLY uses charge() - doesn't need inventory or receipts
    }
}
```

#### Interface 2: InventoryService

**Job: ONLY inventory management**

```java
public interface InventoryService {
    void reserve(Cart cart);  // Single, focused method
}
```

**Who uses this?** Only code that needs to reserve inventory

```java
public class CheckoutService {
    private final InventoryService inventoryService;
    
    public Order checkout(Cart cart, String cardToken) {
        inventoryService.reserve(cart);
        // ONLY uses reserve() - doesn't need payment or receipts
    }
}
```

#### Interface 3: OrderRepository

**Job: ONLY order persistence**

```java
public interface OrderRepository {
    void save(Order order);
    Order find(String orderId);
}
```

**Who uses this?** Only code that needs to persist orders

```java
public class CheckoutService {
    private final OrderRepository orderRepository;
    
    public Order checkout(Cart cart, String cardToken) {
        orderRepository.save(order);
        // ONLY uses save() - doesn't need payment or inventory
    }
}
```

#### Interface 4: ReceiptSender

**Job: ONLY sending receipts**

```java
public interface ReceiptSender {
    void send(Order order);
}
```

**Who uses this?** Only code that needs to send receipts

```java
public class CheckoutService {
    private final ReceiptSender receiptSender;
    
    public Order checkout(Cart cart, String cardToken) {
        receiptSender.send(order);
        // ONLY uses send() - doesn't need payment or inventory
    }
}
```

#### Creating Tiny Test Doubles (Easy!)

**Before (ISP Violation):**
```java
public class FakeCheckoutGateway implements CheckoutGateway {
    // Implement 11 methods to test 1 feature
    // 💩 Bloated, hard to read
}
```

**After (ISP Solution):**
```java
public class FakePaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentResult charge(String orderId, Money amount) {
        return PaymentResult.success(orderId);
    }
    // That's it! 1 method.
}

public class FakeInventoryService implements InventoryService {
    @Override
    public void reserve(Cart cart) {
        // Pretend it succeeded
    }
    // That's it! 1 method.
}

public class FakeOrderRepository implements OrderRepository {
    private final Map<String, Order> orders = new HashMap<>();
    
    @Override
    public void save(Order order) {
        orders.put(order.getId(), order);
    }
    
    @Override
    public Order find(String orderId) {
        return orders.get(orderId);
    }
    // That's it! 2 methods.
}

public class FakeReceiptSender implements ReceiptSender {
    @Override
    public void send(Order order) {
        System.out.println("Receipt sent: " + order.getId());
    }
    // That's it! 1 method.
}
```

#### Test Code is Clearer

```java
@Test
public void testPaymentProcessing() {
    // Create test doubles - each super simple
    PaymentProcessor paymentProcessor = new FakePaymentProcessor();
    InventoryService inventoryService = new FakeInventoryService();
    OrderRepository orderRepository = new FakeOrderRepository();
    ReceiptSender receiptSender = new FakeReceiptSender();
    
    // Compose the service
    CheckoutService checkoutService = new CheckoutService(
        paymentProcessor,
        inventoryService,
        orderRepository,
        receiptSender
    );
    
    // Test it
    Order order = checkoutService.checkout(cart, "token");
    
    // Assert - clear what we're testing
    assertTrue(order.getId() != null);
}
```

### 📊 Comparison Table

| Aspect | VIOLATION | SOLUTION |
|--------|-----------|----------|
| **Interface methods** | 11 unrelated | 1-2 related |
| **What to implement** | All 11 | Only what you need |
| **Interface name** | "CheckoutGateway" (unclear) | "PaymentProcessor" (clear) |
| **Test double lines** | 100+ lines | 5-10 lines |
| **Coupling** | Tight (depend on 11) | Loose (depend on 1-2) |
| **Reusability** | ❌ Can't use elsewhere | ✅ Use anywhere |
| **Maintenance** | ❌ Hard | ✅ Easy |

### 🎯 Before & After Code

**BEFORE (Violation):**
```java
// Forced to implement all 11 methods even though I only need payment!
public class PaymentTestDouble implements CheckoutGateway {
    @Override
    public PaymentResult processPayment(Money amount, String cardToken) {
        return PaymentResult.success("fake-123");  // USED
    }
    
    @Override
    public void reserveInventory(String productId, int quantity) {
        // UNUSED - forced to implement
    }
    
    @Override
    public void releaseInventory(String productId, int quantity) {
        // UNUSED - forced to implement
    }
    
    @Override
    public boolean hasInventory(String productId, int quantity) {
        // UNUSED - forced to implement
        return true;
    }
    
    @Override
    public void saveOrder(Order order) {
        // UNUSED - forced to implement
    }
    
    // ... 6 more unused methods ...
}
```

**AFTER (Solution):**
```java
// Only implement what you actually use!
public class FakePaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentResult charge(String orderId, Money amount) {
        return PaymentResult.success(orderId);  // USED
    }
    // DONE! No unused methods.
}
```

---

---

## 5. DIP Violation 🔴 Dependency Inversion Principle

### 📍 Location
`src/main/java/com/example/principle5_dip/violation/TightlyCoupledCheckoutService.java`

### ❌ What Was The Violation?

The `TightlyCoupledCheckoutService` **created its own dependencies** instead of receiving them:

```java
public class TightlyCoupledCheckoutService {
    
    public Order checkout(Cart cart, String cardToken) {
        // VIOLATION 1: Creating InventoryService directly
        InventoryService inventory = new InMemoryInventoryService();
        
        // VIOLATION 2: Creating PaymentProcessor directly
        PaymentProcessor paymentProcessor = new StripePaymentProcessor();
        
        // VIOLATION 3: Creating OrderRepository directly
        OrderRepository orderRepository = new InMemoryOrderRepository();
        
        // VIOLATION 4: Creating ReceiptSender directly
        ReceiptSender receiptSender = new EmailReceiptSender();
        
        // Now use them...
        inventory.reserve(cart);
        PaymentResult result = paymentProcessor.charge(order.getId(), price);
        orderRepository.save(order);
        receiptSender.send(order);
        
        return order;
    }
}
```

### 🚨 Why Is This A Problem?

**Hard Coded Dependencies:**

```
✗ Using Stripe forever? Hard to change
✗ Need to use PayPal? Edit this class
✗ Need to test with fake payment? Edit this class
✗ Need different inventory system? Edit this class
✗ Need to send SMS instead of email? Edit this class
```

**Real Consequences:**

```java
// Problem 1: Can't test without real Stripe
@Test
public void testCheckout() {
    TightlyCoupledCheckoutService service = new TightlyCoupledCheckoutService();
    // service.checkout() will try to charge REAL credit cards!
    // 😞 Can't test without hitting real systems
}

// Problem 2: Can't use with PayPal
// Stripe is hardcoded - if your business switches to PayPal, rewrite service

// Problem 3: Can't reuse for different configurations
// Business wants: Test setup with fake processors
//                Dev setup with PayPal
//                Prod setup with Stripe
// You need 3 different classes! 😞

// Problem 4: Tight coupling
public class TightlyCoupledCheckoutService {
    // Depends on InMemoryInventoryService (concrete)
    // Depends on StripePaymentProcessor (concrete)
    // Depends on InMemoryOrderRepository (concrete)
    // Depends on EmailReceiptSender (concrete)
    // Can't swap any of them without editing this file!
}
```

### ✅ How Was It Solved?

**Solution: Dependency Injection + Composition Root**

#### Step 1: Depend on Abstractions (Interfaces), Not Concrete Classes

**BEFORE:**
```java
public class TightlyCoupledCheckoutService {
    public Order checkout(Cart cart) {
        InventoryService inventory = new InMemoryInventoryService();  // Concrete
        PaymentProcessor processor = new StripePaymentProcessor();     // Concrete
        // ...
    }
}
```

**AFTER:**
```java
public class LooselySharedCheckoutService {
    // Depend on interfaces, not concrete classes
    private final PaymentProcessor paymentProcessor;
    private final InventoryService inventoryService;
    private final OrderRepository orderRepository;
    private final ReceiptSender receiptSender;
    
    // Receive dependencies via constructor (not create them)
    public LooselySharedCheckoutService(
            PaymentProcessor paymentProcessor,
            InventoryService inventoryService,
            OrderRepository orderRepository,
            ReceiptSender receiptSender) {
        this.paymentProcessor = paymentProcessor;
        this.inventoryService = inventoryService;
        this.orderRepository = orderRepository;
        this.receiptSender = receiptSender;
    }
    
    public Order checkout(Cart cart, String cardToken) {
        // Use dependencies - don't care which implementation
        inventoryService.reserve(cart);
        PaymentResult result = paymentProcessor.charge(order.getId(), price);
        orderRepository.save(order);
        receiptSender.send(order);
        return order;
    }
}
```

**Key: Dependencies come IN via constructor, not created INSIDE**

#### Step 2: Create a Composition Root (AppConfig)

**Single place where all wiring happens:**

```java
public class AppConfig {
    // Configuration 1: Stripe + 10% tax (for production)
    public static LooselySharedCheckoutService createCheckoutServiceWithStripe() {
        // Wire the Stripe configuration
        TaxCalculator taxCalculator = new FlatTaxCalculator(0.10);
        DiscountCalculator discounts = new NoDiscountPolicy();
        
        PaymentProcessor paymentProcessor = new StripePaymentProcessorImpl(
            "sk_live_key_here"
        );
        InventoryService inventoryService = new InMemoryInventoryService();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        ReceiptSender receiptSender = new EmailReceiptSender();
        
        return new LooselySharedCheckoutService(
            paymentProcessor,
            inventoryService,
            orderRepository,
            receiptSender
        );
    }
    
    // Configuration 2: PayPal + 8% tax (alternative)
    public static LooselySharedCheckoutService createCheckoutServiceWithPayPal() {
        // Wire the PayPal configuration
        TaxCalculator taxCalculator = new FlatTaxCalculator(0.08);
        DiscountCalculator discounts = new CompositeDiscountCalculator(Arrays.asList(
            new PercentageOff(0.10),
            new Buy2Get1Cheapest()
        ));
        
        PaymentProcessor paymentProcessor = new PayPalPaymentProcessorImpl(
            "paypal_key_here"
        );
        InventoryService inventoryService = new InMemoryInventoryService();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        ReceiptSender receiptSender = new EmailReceiptSender();
        
        return new LooselySharedCheckoutService(
            paymentProcessor,
            inventoryService,
            orderRepository,
            receiptSender
        );
    }
    
    // Configuration 3: Test doubles (for testing)
    public static LooselySharedCheckoutService createCheckoutServiceForTesting() {
        // Wire with fake implementations - no real charges!
        PaymentProcessor paymentProcessor = new FakePaymentProcessor();
        InventoryService inventoryService = new FakeInventoryService();
        OrderRepository orderRepository = new FakeOrderRepository();
        ReceiptSender receiptSender = new FakeReceiptSender();
        
        return new LooselySharedCheckoutService(
            paymentProcessor,
            inventoryService,
            orderRepository,
            receiptSender
        );
    }
}
```

#### Step 3: Use In Different Scenarios

**Scenario 1: Production (Stripe)**
```java
CheckoutService service = AppConfig.createCheckoutServiceWithStripe();
Order order = service.checkout(cart, cardToken);
// Uses real Stripe, real inventory, real database
```

**Scenario 2: Alternative (PayPal)**
```java
CheckoutService service = AppConfig.createCheckoutServiceWithPayPal();
Order order = service.checkout(cart, cardToken);
// Uses real PayPal, real inventory, real database
```

**Scenario 3: Testing**
```java
@Test
public void testCheckout() {
    CheckoutService service = AppConfig.createCheckoutServiceForTesting();
    // service.checkout() uses FAKE processors - no real charges!
    
    Order order = service.checkout(cart, "fake-token");
    
    // Safe to test - no real charges, no real database, no real emails
    assertNotNull(order.getId());
}
```

### 📊 Comparison Table

| Aspect | VIOLATION | SOLUTION |
|--------|-----------|----------|
| **Create dependencies** | ❌ Inside class | ✅ Outside (Composition Root) |
| **Swap implementations** | ❌ Edit class | ✅ Create config method |
| **Test with fakes** | ❌ Hard/impossible | ✅ Easy (AppConfig.createForTesting) |
| **Number of versions** | ❌ Need multiple classes | ✅ One class, many configs |
| **Dependency flow** | ❌ Upside down (up creates down) | ✅ Right way (down depends up) |
| **Testability** | ❌ Coupled to real systems | ✅ Can inject fakes |
| **Maintainability** | ❌ Changes scatter everywhere | ✅ All changes in AppConfig |

### 🎯 Before & After Code

**BEFORE (Violation):**
```java
// Hard-coded dependencies - stuck with them forever
public class TightlyCoupledCheckoutService {
    public Order checkout(Cart cart, String cardToken) {
        // Creates its own dependencies - can't change!
        InventoryService inventory = new InMemoryInventoryService();
        PaymentProcessor processor = new StripePaymentProcessor();  // FOREVER STRIPE
        OrderRepository repo = new InMemoryOrderRepository();
        ReceiptSender sender = new EmailReceiptSender();
        
        // Use them...
        processor.charge(order.getId(), price);
    }
}

// Testing: Can't avoid real Stripe!
@Test
public void testCheckout() {
    TightlyCoupledCheckoutService service = new TightlyCoupledCheckoutService();
    Order order = service.checkout(cart, "4111-1111-1111-1111");  // Real card!
    // 😞 Charges real credit card in test
}
```

**AFTER (Solution):**
```java
// Receives dependencies - can swap any of them
public class LooselySharedCheckoutService {
    private final PaymentProcessor paymentProcessor;
    private final InventoryService inventoryService;
    private final OrderRepository orderRepository;
    private final ReceiptSender receiptSender;
    
    public LooselySharedCheckoutService(
            PaymentProcessor paymentProcessor,
            InventoryService inventoryService,
            OrderRepository orderRepository,
            ReceiptSender receiptSender) {
        this.paymentProcessor = paymentProcessor;
        this.inventoryService = inventoryService;
        this.orderRepository = orderRepository;
        this.receiptSender = receiptSender;
    }
    
    public Order checkout(Cart cart, String cardToken) {
        paymentProcessor.charge(order.getId(), price);
    }
}

// Testing: Can inject fakes - no real charges!
@Test
public void testCheckout() {
    CheckoutService service = AppConfig.createCheckoutServiceForTesting();
    Order order = service.checkout(cart, "fake-token");
    // ✅ Uses FakePaymentProcessor - no real charges!
}

// Production: Easy to swap configuration
CheckoutService prodService = AppConfig.createCheckoutServiceWithStripe();
CheckoutService altService = AppConfig.createCheckoutServiceWithPayPal();
// Easy! Just call different method.
```

---

---

## 📋 Summary of All Violations

| Principle | Violation | Root Cause | Solution | Benefit |
|-----------|-----------|-----------|----------|---------|
| **SRP** | MonolithicCheckout (7 jobs) | One class doing everything | 9 focused classes | Easy to test, maintain, reuse |
| **OCP** | MonolithicDiscountCalculator (11 if-else) | Must edit to extend | Strategy Pattern + Composition | Add features without editing |
| **LSP** | DelayedPaymentProcessor | Returns success but charges later | All charge synchronously & idempotently | Can trust contract |
| **ISP** | CheckoutGateway (11 methods) | Depend on all methods | 4 focused interfaces | Implement only what you need |
| **DIP** | TightlyCoupledCheckoutService | Creates own dependencies | Dependency Injection + AppConfig | Can swap any implementation |

---

## 🎓 Key Takeaways

1. **SRP**: Each class should have ONE reason to change
2. **OCP**: Extend by adding new code, not changing old code
3. **LSP**: All implementations must respect the contract (be truly substitutable)
4. **ISP**: Depend on narrow interfaces, not fat ones
5. **DIP**: Depend on abstractions (interfaces), not concrete classes

---

## 📚 Where to Go Next

- Read individual principle files to see code examples
- Check `/src/main/java/com/example/principle*_*/violation/` for violations
- Check `/src/main/java/com/example/principle*_*/compliant/` for solutions
- Run tests to see principles in action: `mvn test`
- Run demo to see integration: `mvn compile exec:java -Dexec.mainClass="com.example.demo.CheckoutDemo"`

---

**Happy Learning!** 🚀
