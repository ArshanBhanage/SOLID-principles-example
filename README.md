# SOLID Principles - Checkout & Payments Kata

A comprehensive, **real-world learning project** demonstrating SOLID principles through a checkout system. Each principle includes both **violation examples** and **compliant examples** so you can see the contrast clearly.

## 🎯 Project Structure

```
checkout-kata/
├── src/main/java/
│   ├── com/example/core/               # Domain models
│   │   ├── Money.java                  # Value object
│   │   ├── Product.java                # Product model
│   │   ├── Cart.java                   # Shopping cart
│   │   ├── CartLine.java              # Cart line item
│   │   └── Order.java                  # Order aggregate
│   │
│   ├── com/example/principle1_srp/     # ✅ Single Responsibility Principle
│   │   ├── violation/
│   │   │   └── MonolithicCheckout.java # ❌ One class doing everything
│   │   └── compliant/
│   │       ├── QuoteService.java       # ✅ Only prices carts
│   │       ├── CheckoutService.java    # ✅ Only orchestrates
│   │       ├── OrderFactory.java       # ✅ Only creates orders
│   │       ├── TaxCalculator.java      # Interface
│   │       ├── DiscountPolicies.java   # Interface
│   │       └── [more interfaces...]
│   │
│   ├── com/example/principle2_ocp/     # ✅ Open/Closed Principle
│   │   ├── violation/
│   │   │   └── MonolithicDiscountCalculator.java # ❌ Must edit to add discounts
│   │   └── compliant/
│   │       ├── DiscountPolicy.java     # Interface
│   │       ├── CompositeDiscountCalculator.java  # ✅ No changes needed!
│   │       └── policies/
│   │           ├── NoDiscount.java
│   │           ├── PercentageOff.java
│   │           └── Buy2Get1Cheapest.java # New policy, no code changes!
│   │
│   ├── com/example/principle3_lsp/     # ✅ Liskov Substitution Principle
│   │   ├── violation/
│   │   │   └── DelayedPaymentProcessor.java # ❌ Breaks the contract
│   │   └── compliant/
│   │       ├── PaymentProcessor.java   # Interface
│   │       ├── StripePaymentProcessor.java
│   │       ├── PayPalPaymentProcessor.java
│   │       └── GiftCardPaymentProcessor.java # All substitutable!
│   │
│   ├── com/example/principle4_isp/     # ✅ Interface Segregation Principle
│   │   ├── violation/
│   │   │   └── CheckoutGateway.java    # ❌ Fat interface (11 methods)
│   │   └── compliant/
│   │       ├── PaymentProcessor.java   # ✅ Lean interface (1 method)
│   │       ├── InventoryService.java   # ✅ Lean interface
│   │       ├── OrderRepository.java    # ✅ Lean interface
│   │       ├── ReceiptSender.java      # ✅ Lean interface
│   │       └── Fake*.java              # Tiny test doubles!
│   │
│   ├── com/example/principle5_dip/     # ✅ Dependency Inversion Principle
│   │   ├── violation/
│   │   │   └── TightlyCoupledCheckoutService.java # ❌ Depends on concrete classes
│   │   └── compliant/
│   │       └── LooselySharedCheckoutService.java  # ✅ Depends on interfaces
│   │
│   ├── com/example/infrastructure/
│   │   ├── adapters/                   # Implementations
│   │   │   ├── InMemoryInventoryService.java
│   │   │   ├── InMemoryOrderRepository.java
│   │   │   ├── EmailReceiptSender.java
│   │   │   ├── StripePaymentProcessorImpl.java
│   │   │   ├── PayPalPaymentProcessorImpl.java
│   │   │   └── TaxCalculators.java
│   │   └── config/
│   │       └── AppConfig.java          # 🔧 Composition root (DIP!)
│   │
│   ├── com/example/demo/
│   │   └── CheckoutDemo.java           # Run this to see it all in action!
│   │
│   └── com/example/tests/              # Test examples
│       ├── CheckoutServiceTests.java
│       ├── DiscountPolicyTests.java
│       └── PaymentProcessorSubstitutabilityTests.java
```

## 📚 The Five SOLID Principles

### 1️⃣ **SRP - Single Responsibility Principle**

> A class should have ONE reason to change.

#### ❌ Violation: `MonolithicCheckout`
```
Reasons to change:
1. Tax calculation logic → Edit MonolithicCheckout
2. Discount policy → Edit MonolithicCheckout
3. Payment processing → Edit MonolithicCheckout
4. Inventory reservation → Edit MonolithicCheckout
5. Receipt sending → Edit MonolithicCheckout
6. Order persistence → Edit MonolithicCheckout
7. Checkout orchestration → Edit MonolithicCheckout

Result: Change one thing, break seven others!
```

#### ✅ Compliant: `QuoteService`, `CheckoutService`, `OrderFactory`
```
QuoteService reason to change:
→ HOW we calculate prices

CheckoutService reason to change:
→ THE STEPS of checkout (orchestration)

OrderFactory reason to change:
→ HOW we create orders

Result: Each class is focused, testable, maintainable.
```

**Real-world analogy**: 
- ❌ One teacher does teaching, janitor work, administration, cooking
- ✅ Teacher teaches, janitor cleans, principal administers, cook cooks

---

### 2️⃣ **OCP - Open/Closed Principle**

> Open for **extension**, closed for **modification**.

#### ❌ Violation: `MonolithicDiscountCalculator`
```java
// To add a new discount type, you MUST:
// 1. Add a new field
// 2. Edit the constructor
// 3. Edit the calculateDiscount() method
// 4. Update tests

// This is "Closed for extension, Open for modification" - backwards!
```

#### ✅ Compliant: `CompositeDiscountCalculator` + `DiscountPolicy`
```java
// To add a new discount type:
// 1. Create new class: implements DiscountPolicy
// 2. Done! CompositeDiscountCalculator never changes!

// Add a NEW discount:
class VolumeDiscount implements DiscountPolicy {
    @Override
    public Money apply(Cart cart) {
        // New behavior, no changes to existing code!
    }
}

// Use it:
calculator.addPolicy(new VolumeDiscount());
```

**Real-world analogy**:
- ❌ Electric outlet: Modify it every time you add a new appliance
- ✅ Electric outlet: Stays the same, appliances conform to it

---

### 3️⃣ **LSP - Liskov Substitution Principle**

> Subtypes must be **substitutable** for their supertypes.

#### ❌ Violation: `DelayedPaymentProcessor`
```java
// Violates contract:
// - Charge succeeds immediately, but payment happens later
// - Code expects transaction ID now, it's null
// - Calling twice might not be idempotent

// You CAN'T substitute this for PaymentProcessor!
```

#### ✅ Compliant: `StripePaymentProcessor`, `PayPalPaymentProcessor`, `GiftCardPaymentProcessor`
```java
// All respect the same contract:
// 1. Charge immediately
// 2. Return success/failure immediately
// 3. Transaction ID available on success
// 4. Idempotent: same order ID = same result

// You CAN substitute any of these for each other!
public void pay(Order order, PaymentProcessor processor) {
    // Works with Stripe, PayPal, GiftCard - ANY implementation!
    PaymentResult result = processor.charge(order, amount);
}
```

**Real-world analogy**:
- ❌ Car rental company that sometimes gives you a boat
- ✅ Car rental company that always gives you a car (might be different model, but always a car)

---

### 4️⃣ **ISP - Interface Segregation Principle**

> Clients should NOT depend on interfaces they don't use.

#### ❌ Violation: `CheckoutGateway` (Fat Interface)
```java
public interface CheckoutGateway {
    // Payment (you use this)
    PaymentResult processPayment(...);
    
    // Inventory (you don't need this in this test)
    void reserveInventory(...);
    void releaseInventory(...);
    boolean hasInventory(...);
    
    // Order (you don't need this)
    void saveOrder(...);
    Optional<Order> findOrder(...);
    void deleteOrder(...);
    
    // Receipt (you don't need this)
    void sendEmailReceipt(...);
    void sendSmsReceipt(...);
    void sendReceiptToPrinter(...);
    
    // Notifications (you definitely don't need this)
    void notifyWarehouse(...);
    void notifyCustomer(...);
    void notifyAnalytics(...);
}

// Test double must implement ALL 11 methods even if you only use 1!
```

#### ✅ Compliant: Lean Interfaces
```java
public interface PaymentProcessor {
    PaymentResult charge(Order order, Money amount);  // That's it!
}

// Test double is tiny:
class FakePaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentResult charge(Order order, Money amount) {
        return new FakePaymentResult(true, "FAKE-ID", null);
    }
}
```

**Benefits**:
- ✅ Test doubles are TINY (1 method vs 11)
- ✅ Each interface has ONE purpose
- ✅ Easy to understand what each service does

**Real-world analogy**:
- ❌ "Vehicle" interface with flying, driving, swimming methods → Car must implement flying!
- ✅ "Vehicle", "Aircraft", "Boat" interfaces → Car only needs Vehicle

---

### 5️⃣ **DIP - Dependency Inversion Principle**

> Depend on **abstractions**, not **concrete** implementations.

#### ❌ Violation: `TightlyCoupledCheckoutService`
```java
public class TightlyCoupledCheckoutService {
    // Hard-wired to concrete classes!
    private final InMemoryInventory inventory = new InMemoryInventory();
    private final StripePaymentProcessor payment = new StripePaymentProcessor();
    private final InMemoryOrderRepository repository = new InMemoryOrderRepository();
    
    // Can't swap implementations without editing this class!
}
```

#### ✅ Compliant: `LooselySharedCheckoutService`
```java
public class LooselySharedCheckoutService {
    // Depends on INTERFACES!
    private final PaymentProcessor paymentProcessor;
    private final InventoryService inventoryService;
    private final OrderRepository orderRepository;
    
    // Constructor injection - dependencies provided!
    public LooselySharedCheckoutService(
            PaymentProcessor paymentProcessor,
            InventoryService inventoryService,
            OrderRepository orderRepository) {
        this.paymentProcessor = paymentProcessor;
        this.inventoryService = inventoryService;
        this.orderRepository = orderRepository;
    }
    
    // Can swap ANY implementation without changing this class!
}
```

#### 🔧 Composition Root: `AppConfig`
```java
public class AppConfig {
    public static CheckoutService createCheckoutServiceWithStripe() {
        // All dependencies created here - ONE place!
        return new CheckoutService(
            new StripePaymentProcessorImpl(),  // ← Swap to PayPal here
            new InMemoryInventoryService(),   // ← Swap to database here
            new InMemoryOrderRepository(),    // ← Swap to file-based here
            new EmailReceiptSender()          // ← Swap to SMS here
        );
    }
}
```

**Real-world analogy**:
- ❌ Engine hard-wired to gas pump → Can't use diesel or electric
- ✅ Engine has fuel inlet → Works with gas, diesel, electric - anything

---

## 🚀 Running the Examples

### Build the project:
```bash
cd checkout-kata
mvn clean compile
```

### Run the demo:
```bash
mvn compile exec:java -Dexec.mainClass="com.example.demo.CheckoutDemo"
```

### Run the tests:
```bash
mvn test
```

---

## 💡 Key Learning Points

### SRP - Read These Files in Order:
1. `MonolithicCheckout.java` (violation) - See all the reasons to change
2. `QuoteService.java` (compliant) - One reason: pricing logic
3. `CheckoutService.java` (compliant) - One reason: orchestration
4. `OrderFactory.java` (compliant) - One reason: creation logic

### OCP - Read These Files in Order:
1. `MonolithicDiscountCalculator.java` (violation) - Must edit to add discount
2. `DiscountPolicy.java` (interface) - Extension point
3. `PercentageOff.java` (implementation)
4. `Buy2Get1Cheapest.java` (NEW implementation, no other changes!)
5. `CompositeDiscountCalculator.java` (never changes)

### LSP - Read These Files in Order:
1. `DelayedPaymentProcessor.java` (violation) - Breaks contract
2. `PaymentProcessor.java` (interface) - The contract
3. `StripePaymentProcessor.java` (implementation)
4. `PayPalPaymentProcessor.java` (implementation)
5. `GiftCardPaymentProcessor.java` (implementation)
6. Tests show all are substitutable

### ISP - Read These Files in Order:
1. `CheckoutGateway.java` (violation) - Fat interface
2. `PaymentProcessor.java` (compliant) - Lean interface
3. `FakePaymentProcessor.java` - Tiny test double
4. Compare with `FakeCheckoutGateway.java` - Bloated test double

### DIP - Read These Files in Order:
1. `TightlyCoupledCheckoutService.java` (violation)
2. `LooselySharedCheckoutService.java` (compliant)
3. `AppConfig.java` (composition root)
4. See how you can swap implementations

---

## 🎓 Exercises

### Exercise 1: Add a new discount policy (OCP)
Create `FixedAmountDiscount` that gives a fixed $10 off:
```java
public class FixedAmountDiscount implements DiscountPolicy {
    @Override
    public Money apply(Cart cart) {
        return new Money(10);
    }
}
```
Add it to `AppConfig` - NO other changes needed!

### Exercise 2: Swap payment processors (DIP + ISP)
In `AppConfig.createCheckoutServiceWithPayPal()`, change:
```java
// FROM:
PaymentProcessor paymentProcessor = new StripePaymentProcessorImpl();
// TO:
PaymentProcessor paymentProcessor = new PayPalPaymentProcessorImpl();
```
That's it! Everything else works.

### Exercise 3: Create a file-based order repository (DIP + ISP)
1. Create `FileBasedOrderRepository implements OrderRepository`
2. Use it in `AppConfig`
3. See how `CheckoutService` doesn't change

### Exercise 4: Add a new payment processor (LSP)
1. Create `ApplePayPaymentProcessor implements PaymentProcessor`
2. Ensure it's idempotent like others
3. Use it in `AppConfig`
4. All tests still pass!

### Exercise 5: Create a SMS receipt sender (ISP)
1. Create `SmsReceiptSender implements ReceiptSender`
2. Use it in `AppConfig`
3. See how tiny it is (one method)

---

## 🔗 Design Pattern Connections

This kata demonstrates several design patterns:

| Pattern | Principle | Location |
|---------|-----------|----------|
| **Strategy** | OCP, DIP | `DiscountPolicy`, `PaymentProcessor`, `TaxCalculator` |
| **Decorator/Composite** | OCP | `CompositeDiscountCalculator` |
| **Factory** | SRP | `OrderFactory` |
| **Dependency Injection** | DIP | Constructor injection in all services |
| **Adapter** | ISP, DIP | `StripePaymentProcessorImpl`, `InMemoryOrderRepository` |
| **Composition Root** | DIP | `AppConfig` |
| **Repository** | ISP, DIP | `OrderRepository` interface |

---

## 🤔 Common Mistakes to Avoid

### ❌ Mixing concerns in one class
```java
class OrderService {
    void saveOrder(Order order) { /* database code */ }
    void calculateTax(Order order) { /* tax code */ }
    void sendReceipt(Order order) { /* email code */ }
}
// SRP violation! One reason? Four reasons!
```

### ✅ Separate concerns
```java
class OrderRepository { void save(Order order) { } }
class TaxCalculator { Money calculateTaxFor(Cart cart) { } }
class ReceiptSender { void send(Order order) { } }
// Each has ONE reason to change
```

---

## 📖 Further Reading

- **SRP**: A class should have a single, well-defined responsibility
- **OCP**: Extension through interfaces, not modification of existing code
- **LSP**: Derived classes must be usable wherever base classes are used
- **ISP**: Interfaces should be specific to client needs, not "fat"
- **DIP**: Depend on abstractions, not concrete implementations

---

## 🎯 Summary

This kata shows that SOLID isn't just theory - it's practical:

✅ **Code is easier to test** (inject test doubles)
✅ **Code is easier to extend** (new types without changing existing)
✅ **Code is easier to maintain** (changes don't cascade)
✅ **Code is easier to understand** (each class has one job)
✅ **Code is flexible** (swap implementations easily)

The key insight: **SOLID makes code SOLID - it doesn't crack under pressure!**

---

*Happy learning! Run the demo, read the code, and try the exercises! 🚀*
