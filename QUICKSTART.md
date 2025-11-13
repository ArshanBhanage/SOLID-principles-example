# SOLID Principles - Quick Start Guide

## 🚀 Get Started in 5 Minutes

### 1. Clone/View the Code Structure
The project is organized by principle:
```
src/main/java/
├── principle1_srp/       → Single Responsibility
├── principle2_ocp/       → Open/Closed
├── principle3_lsp/       → Liskov Substitution
├── principle4_isp/       → Interface Segregation
├── principle5_dip/       → Dependency Inversion
```

### 2. Read in This Order

**Day 1: Understand the Domain**
- Read `core/Money.java`, `core/Product.java`, `core/Cart.java`, `core/Order.java`
- These are your core models - they never change

**Day 2: SRP - Single Responsibility**
- Read `principle1_srp/violation/MonolithicCheckout.java` (see all the problems)
- Read `principle1_srp/compliant/QuoteService.java` (ONE job: quote)
- Read `principle1_srp/compliant/CheckoutService.java` (ONE job: orchestrate)
- Read `principle1_srp/compliant/OrderFactory.java` (ONE job: create orders)

**Day 3: OCP - Open/Closed**
- Read `principle2_ocp/violation/MonolithicDiscountCalculator.java` (must edit to add discount)
- Read `principle2_ocp/compliant/DiscountPolicy.java` (interface)
- Read `principle2_ocp/compliant/policies/NoDiscount.java`
- Read `principle2_ocp/compliant/policies/PercentageOff.java`
- Read `principle2_ocp/compliant/policies/Buy2Get1Cheapest.java` (NEW, added without editing anything!)
- Run test in `tests/DiscountPolicyTests.java`

**Day 4: LSP - Liskov Substitution**
- Read `principle3_lsp/violation/DelayedPaymentProcessor.java` (breaks contract)
- Read `principle3_lsp/compliant/PaymentProcessor.java` (the contract)
- Read `principle3_lsp/compliant/StripePaymentProcessor.java`
- Read `principle3_lsp/compliant/PayPalPaymentProcessor.java`
- Read `principle3_lsp/compliant/GiftCardPaymentProcessor.java` (all substitutable!)
- Run test in `tests/PaymentProcessorSubstitutabilityTests.java`

**Day 5: ISP - Interface Segregation**
- Read `principle4_isp/violation/CheckoutGateway.java` (fat interface with 11 methods)
- See `principle4_isp/violation/FakeCheckoutGateway.java` (huge test double)
- Read `principle4_isp/compliant/PaymentProcessor.java` (tiny interface!)
- Read `principle4_isp/compliant/FakePaymentProcessor.java` (tiny test double!)
- Notice the contrast

**Day 6: DIP - Dependency Inversion**
- Read `principle5_dip/violation/TightlyCoupledCheckoutService.java` (depends on concrete classes)
- Read `principle5_dip/compliant/LooselySharedCheckoutService.java` (depends on interfaces)
- Read `infrastructure/config/AppConfig.java` (composition root - where wiring happens)
- See how `AppConfig` is the ONE place to change implementations

**Day 7: Run the Demo**
```bash
mvn compile exec:java -Dexec.mainClass="com.example.demo.CheckoutDemo"
```

### 3. Try the Exercises

**Exercise 1: Add a Fixed Discount (OCP)**
```java
// Create new file:
// src/main/java/com/example/principle2_ocp/compliant/policies/FixedAmountDiscount.java

public class FixedAmountDiscount implements DiscountPolicy {
    private final Money amount;
    
    public FixedAmountDiscount(Money amount) {
        this.amount = amount;
    }
    
    @Override
    public Money apply(Cart cart) {
        return amount;
    }
}
```

Then use it in `AppConfig.java`:
```java
List<DiscountPolicy> policies = new ArrayList<>();
policies.add(new FixedAmountDiscount(new Money(15)));  // NEW!
```

✅ NO OTHER CHANGES NEEDED! This is OCP in action.

**Exercise 2: Swap Payment Processors (DIP)**
In `AppConfig.java`, change this line:
```java
// FROM:
PaymentProcessor paymentProcessor = new StripePaymentProcessorImpl();

// TO:
PaymentProcessor paymentProcessor = new PayPalPaymentProcessorImpl();
```

✅ That's it! Everything still works. This is DIP in action.

**Exercise 3: Create a File-Based Repository (DIP + ISP)**
```java
// Create: InMemoryOrderRepository.java

public class FileBasedOrderRepository implements OrderRepository {
    private final String filename;
    
    public FileBasedOrderRepository(String filename) {
        this.filename = filename;
    }
    
    @Override
    public void save(Order order) {
        // Write to file
    }
    
    @Override
    public Optional<Order> find(String id) {
        // Read from file
    }
}
```

Use in `AppConfig`:
```java
OrderRepository repository = new FileBasedOrderRepository("orders.json");
```

✅ DIP allows you to swap implementations at the composition root.

### 4. Run Tests
```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=CheckoutServiceTests
mvn test -Dtest=DiscountPolicyTests
mvn test -Dtest=PaymentProcessorSubstitutabilityTests
```

---

## 📝 Key Takeaways

### 🎯 SRP - Single Responsibility Principle
- **One reason to change** = One responsibility
- Split `MonolithicCheckout` into `QuoteService`, `CheckoutService`, `OrderFactory`
- Each class changes for a different reason

### 🎯 OCP - Open/Closed Principle
- **Open for extension, closed for modification**
- Add `Buy2Get1Cheapest` discount without editing `CompositeDiscountCalculator`
- Extension point: `DiscountPolicy` interface

### 🎯 LSP - Liskov Substitution Principle
- **Subtypes are substitutable for supertypes**
- All payment processors respect the contract
- You can swap `StripePaymentProcessor` for `PayPalPaymentProcessor` without side effects

### 🎯 ISP - Interface Segregation Principle
- **Clients don't depend on methods they don't use**
- Instead of fat `CheckoutGateway`, have lean `PaymentProcessor`, `InventoryService`, etc.
- Test doubles are TINY (1 method vs 11 methods)

### 🎯 DIP - Dependency Inversion Principle
- **Depend on abstractions, not concrete classes**
- `CheckoutService` depends on interfaces
- `AppConfig` is the composition root where implementations are wired

---

## 🔍 File Navigation

| Principle | Violation | Compliant | Interface |
|-----------|-----------|-----------|-----------|
| **SRP** | `MonolithicCheckout` | `QuoteService`<br/>`CheckoutService`<br/>`OrderFactory` | (interfaces already exist) |
| **OCP** | `MonolithicDiscountCalculator` | `CompositeDiscountCalculator` | `DiscountPolicy` |
| **LSP** | `DelayedPaymentProcessor` | `StripePaymentProcessor`<br/>`PayPalPaymentProcessor`<br/>`GiftCardPaymentProcessor` | `PaymentProcessor` |
| **ISP** | `CheckoutGateway` (fat) | `PaymentProcessor`<br/>`InventoryService`<br/>`OrderRepository`<br/>`ReceiptSender` | (these ARE the interfaces) |
| **DIP** | `TightlyCoupledCheckoutService` | `LooselySharedCheckoutService` | `AppConfig` (composition root) |

---

## 💡 Pro Tips

### Tip 1: Understand by Contrasting
Always read the violation first, then the compliant version. The contrast makes the principle clear.

### Tip 2: Follow the Interfaces
Find the interface, then see how different implementations respect the contract.

### Tip 3: Check the Tests
Tests show you what's testable and what's not. ISP makes tests tiny!

### Tip 4: Use the Composition Root
`AppConfig` is your friend. It's the ONE place to change implementations.

### Tip 5: Extension vs. Modification
If you have to edit `QuoteService` to add a discount, you violated OCP.
If you only add a new class, you respected OCP.

---

## 🚨 Common Questions

**Q: Do I have to use all 5 principles?**
A: No, but understanding them helps you design better code. Some projects only need a few.

**Q: Isn't this overengineering?**
A: Not for shared, long-lived code. Not for code that changes frequently. For scripts? Maybe. For business logic? Definitely.

**Q: How do I know which principle to apply?**
A: Ask yourself:
- "Do I have too many reasons to change?" → SRP
- "Do I have to edit this class to add new behavior?" → OCP
- "Is this subtype really substitutable?" → LSP
- "Are my test doubles huge?" → ISP
- "Do I depend on concrete classes?" → DIP

**Q: Can I apply these gradually?**
A: Yes! Start with one principle, then add others. It's not all-or-nothing.

---

## 📚 Additional Learning

- Read the comprehensive README.md for detailed explanations
- Read the demo code in `demo/CheckoutDemo.java`
- Look at how `AppConfig` wires everything together
- Try each exercise and run the tests to verify

---

## 🎓 From Novice to Expert

**Novice**: Write code that works
**Intermediate**: Write code that's easy to test (ISP + DIP)
**Advanced**: Write code that's easy to extend (OCP)
**Expert**: Write code where each class has one job (SRP) and all implementations are substitutable (LSP)

You're learning to be an expert! 🚀

---

**Happy coding!** 💪
