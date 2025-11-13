# 🎓 SOLID Principles Learning Kit - Complete Index

Welcome! This is a comprehensive, self-contained learning project for mastering SOLID principles through a real-world checkout system example.

## 📖 Documentation Index

### Start Here
1. **[QUICKSTART.md](QUICKSTART.md)** - 7-day learning plan with exercises
2. **[README.md](README.md)** - Comprehensive guide with real-world analogies
3. **[FILE_STRUCTURE.md](FILE_STRUCTURE.md)** - Complete file organization

### For Each Principle

#### Principle 1: Single Responsibility (SRP)
- **Concept**: A class should have ONE reason to change
- **Violation File**: `principle1_srp/violation/MonolithicCheckout.java`
- **Compliant Files**: 
  - `principle1_srp/compliant/QuoteService.java` (ONE job: quote)
  - `principle1_srp/compliant/CheckoutService.java` (ONE job: orchestrate)
  - `principle1_srp/compliant/OrderFactory.java` (ONE job: create)
- **Key Insight**: Split responsibilities across classes

#### Principle 2: Open/Closed (OCP)
- **Concept**: Open for EXTENSION, Closed for MODIFICATION
- **Violation File**: `principle2_ocp/violation/MonolithicDiscountCalculator.java`
- **Compliant Files**:
  - `principle2_ocp/compliant/DiscountPolicy.java` (interface)
  - `principle2_ocp/compliant/policies/PercentageOff.java`
  - `principle2_ocp/compliant/policies/Buy2Get1Cheapest.java` (NEW, NO EDITS!)
- **Key Insight**: Use interfaces and composition, not conditionals

#### Principle 3: Liskov Substitution (LSP)
- **Concept**: Subtypes must be substitutable for supertypes
- **Violation File**: `principle3_lsp/violation/DelayedPaymentProcessor.java`
- **Compliant Files**:
  - `principle3_lsp/compliant/PaymentProcessor.java` (interface/contract)
  - `principle3_lsp/compliant/StripePaymentProcessor.java`
  - `principle3_lsp/compliant/PayPalPaymentProcessor.java`
  - `principle3_lsp/compliant/GiftCardPaymentProcessor.java`
- **Test File**: `tests/PaymentProcessorSubstitutabilityTests.java`
- **Key Insight**: Keep contracts consistent, be idempotent

#### Principle 4: Interface Segregation (ISP)
- **Concept**: Clients shouldn't depend on interfaces they don't use
- **Violation File**: `principle4_isp/violation/CheckoutGateway.java` (11 methods!)
- **Compliant Files**:
  - `principle4_isp/compliant/PaymentProcessor.java` (1 method)
  - `principle4_isp/compliant/InventoryService.java` (1 method)
  - `principle4_isp/compliant/OrderRepository.java` (2 methods)
  - `principle4_isp/compliant/ReceiptSender.java` (1 method)
- **Test Doubles**: Tiny fakes (1-2 methods)
- **Key Insight**: Many small interfaces beat one fat interface

#### Principle 5: Dependency Inversion (DIP)
- **Concept**: Depend on abstractions, not concrete classes
- **Violation File**: `principle5_dip/violation/TightlyCoupledCheckoutService.java`
- **Compliant File**: `principle5_dip/compliant/LooselySharedCheckoutService.java`
- **Composition Root**: `infrastructure/config/AppConfig.java`
- **Key Insight**: Inject dependencies, don't create them

## 🏛️ Core Models (Foundation)

All in `core/` package - these never change:

```
Money.java          → Value object for prices
Product.java        → Product definition
CartLine.java       → Item in cart
Cart.java           → Shopping cart
Order.java          → Order aggregate
```

## 🔧 Infrastructure (Real Implementations)

All in `infrastructure/adapters/` and `infrastructure/config/`:

```
InMemoryInventoryService.java       → Inventory implementation
InMemoryOrderRepository.java         → Order persistence
EmailReceiptSender.java              → Receipt sending
StripePaymentProcessorImpl.java       → Stripe payment
PayPalPaymentProcessorImpl.java       → PayPal payment
TaxCalculators.java                  → Tax calculation
AppConfig.java                       → ⭐ COMPOSITION ROOT
```

## 🎬 Demo & Tests

| File | Purpose | Run With |
|------|---------|----------|
| `demo/CheckoutDemo.java` | See SOLID in action | `mvn compile exec:java -Dexec.mainClass="com.example.demo.CheckoutDemo"` |
| `tests/CheckoutServiceTests.java` | Integration tests | `mvn test -Dtest=CheckoutServiceTests` |
| `tests/DiscountPolicyTests.java` | OCP tests | `mvn test -Dtest=DiscountPolicyTests` |
| `tests/PaymentProcessorSubstitutabilityTests.java` | LSP tests | `mvn test -Dtest=PaymentProcessorSubstitutabilityTests` |

## 📚 Learning Strategy

### Week 1: Understand Each Principle

**Day 1-2: SRP**
1. Read `MonolithicCheckout.java` → See the problem (7 reasons to change)
2. Read `QuoteService.java` → Solution (1 reason: pricing)
3. Read `CheckoutService.java` → Solution (1 reason: orchestration)
4. Insight: Each class has ONE reason to change

**Day 3-4: OCP**
1. Read `MonolithicDiscountCalculator.java` → Problem (must edit to add discount)
2. Read `DiscountPolicy.java` → Interface extension point
3. Read `PercentageOff.java` + `Buy2Get1Cheapest.java` → Different implementations
4. Insight: Add new types without editing existing code

**Day 5: LSP**
1. Read `DelayedPaymentProcessor.java` → Breaks contract
2. Read `PaymentProcessor.java` → Define contract
3. See 3 implementations → All respect same contract
4. Insight: Implementations must be truly interchangeable

**Day 6: ISP**
1. Read `CheckoutGateway.java` → 11 methods, bloated
2. Read `PaymentProcessor.java` → 1 method, lean
3. Compare test doubles → Huge vs tiny
4. Insight: Many small interfaces > one fat interface

**Day 7: DIP**
1. Read `TightlyCoupledCheckoutService.java` → Creates dependencies
2. Read `LooselySharedCheckoutService.java` → Receives dependencies
3. Read `AppConfig.java` → Composition root where wiring happens
4. Insight: Depend on abstractions, not concrete classes

### Week 2: Apply Each Principle

**Exercise 1: Add Fixed Amount Discount (OCP)**
- Create new `FixedAmountDiscount.java`
- Implement `DiscountPolicy`
- Add to `AppConfig` - No other changes needed!

**Exercise 2: Swap Payment Processors (DIP)**
- Change one line in `AppConfig` from Stripe to PayPal
- Everything else works!

**Exercise 3: Add File-Based Repository (DIP)**
- Create `FileBasedOrderRepository.java`
- Implement `OrderRepository`
- Use in `AppConfig` - No changes to services!

**Exercise 4: Add SMS Receipt Sender (ISP)**
- Create `SmsReceiptSender.java`
- Implement `ReceiptSender`
- Use in `AppConfig`

**Exercise 5: Create GiftCard Processor (LSP)**
- Create `GiftCardPaymentProcessor.java`
- Implement `PaymentProcessor`
- Ensure idempotency
- Tests still pass!

### Week 3: Integrate and Extend

- Combine all exercises
- Run `CheckoutDemo.java` to see it all work
- Modify `AppConfig` to use different implementations
- See how everything stays loose and flexible

## 🎯 Key Files to Read First

In this order for maximum learning:

```
1. core/Money.java
2. core/Product.java
3. core/Cart.java
4. core/Order.java
   ↓ Now you understand the domain
   
5. principle1_srp/violation/MonolithicCheckout.java
6. principle1_srp/compliant/QuoteService.java
7. principle1_srp/compliant/CheckoutService.java
   ↓ Now you understand SRP
   
8. principle2_ocp/violation/MonolithicDiscountCalculator.java
9. principle2_ocp/compliant/DiscountPolicy.java
10. principle2_ocp/compliant/policies/PercentageOff.java
11. principle2_ocp/compliant/policies/Buy2Get1Cheapest.java
    ↓ Now you understand OCP
    
12. principle3_lsp/violation/DelayedPaymentProcessor.java
13. principle3_lsp/compliant/PaymentProcessor.java
14. principle3_lsp/compliant/StripePaymentProcessor.java
    ↓ Now you understand LSP
    
15. principle4_isp/violation/CheckoutGateway.java
16. principle4_isp/compliant/PaymentProcessor.java
    ↓ Now you understand ISP
    
17. principle5_dip/violation/TightlyCoupledCheckoutService.java
18. principle5_dip/compliant/LooselySharedCheckoutService.java
19. infrastructure/config/AppConfig.java
    ↓ Now you understand DIP
    
20. demo/CheckoutDemo.java
    ↓ Now you see it all work!
```

## 📊 File Statistics

| Aspect | Count |
|--------|-------|
| Total Java files | ~50 |
| Violation examples | 5 |
| Compliant examples | 30+ |
| Test files | 3 |
| Documentation files | 3 |
| Core domain models | 5 |
| Interface definitions | 8+ |
| Implementations | 15+ |

## 🏆 What You'll Master

After completing this project, you will understand:

✅ **SRP**: How to give each class one, clear responsibility
✅ **OCP**: How to extend code through interfaces, not modification
✅ **LSP**: How to design true substitutability contracts
✅ **ISP**: How to keep interfaces focused and client-specific
✅ **DIP**: How to invert dependencies and use composition roots
✅ **Testing**: How to write tests using small, focused test doubles
✅ **Architecture**: How to structure code for flexibility and maintenance
✅ **Real-World**: How to apply these principles in production code

## 🚀 Getting Started

### Quickest Start (10 minutes)
1. Read `QUICKSTART.md`
2. Skim file structure
3. Run `mvn compile exec:java -Dexec.mainClass="com.example.demo.CheckoutDemo"`

### Deep Dive (2-3 hours)
1. Read `README.md` fully
2. Follow the reading order above
3. Run tests: `mvn test`
4. Try one exercise

### Mastery Path (1-2 weeks)
1. Follow the 7-day plan in `QUICKSTART.md`
2. Complete all exercises
3. Create your own implementations
4. Refactor existing code in your projects using these principles

## 💬 Key Phrases to Remember

| Principle | Key Phrase |
|-----------|-----------|
| SRP | "One reason to change" |
| OCP | "Open for extension, closed for modification" |
| LSP | "Substitutable without special cases" |
| ISP | "Clients don't use what they don't need" |
| DIP | "Depend on abstractions, not concretions" |

## 🔗 Design Patterns Included

- **Strategy Pattern** → DIP + OCP (DiscountPolicy, PaymentProcessor)
- **Composite Pattern** → OCP (CompositeDiscountCalculator)
- **Factory Pattern** → SRP (OrderFactory)
- **Repository Pattern** → DIP (OrderRepository interface)
- **Adapter Pattern** → DIP (Concrete implementations)
- **Dependency Injection** → DIP (Constructor injection)
- **Composition Root** → DIP (AppConfig)

## ❓ FAQ

**Q: Do I need Maven?**
A: Recommended but not required. The code is pure Java.

**Q: Can I use this in my IDE?**
A: Yes! Copy the project into your IDE and it will work.

**Q: How long does this take?**
A: 7 days if you follow the plan, or 2-3 hours for a quick overview.

**Q: What if I already know some SOLID?**
A: Start with your weakest principle and work backwards.

**Q: Can I modify the code?**
A: Yes! That's how you learn. Try the exercises!

## 📞 When Stuck

1. **Not understanding a principle?** Read the violation first, then compliant
2. **Not understanding how to extend?** Look at the tests
3. **Not understanding DIP?** Look at AppConfig - it's the key
4. **Not understanding ISP?** Compare fat vs lean interfaces side-by-side
5. **Not understanding LSP?** Look at the test doubles - they're interchangeable

## 🎉 You're Ready!

You now have a complete, self-contained learning resource for SOLID principles. Each principle is covered with:

- ❌ Violation example showing the problem
- ✅ Compliant example showing the solution
- 📚 Clear explanations with real-world analogies
- 🧪 Tests demonstrating the principle
- 💪 Exercises to practice application

**Start with QUICKSTART.md and enjoy the learning journey!** 🚀

---

*Last Updated: November 2025*
*Comprehensive SOLID Principles Learning Project*
