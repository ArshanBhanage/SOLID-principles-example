# 📊 SOLID Principles Visual Guide

## 🎯 The 5 SOLID Principles at a Glance

```
┌─────────────────────────────────────────────────────────────┐
│                    SOLID PRINCIPLES                          │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  S - Single Responsibility Principle (SRP)                  │
│      "One reason to change"                                 │
│      Location: principle1_srp/                              │
│                                                              │
│  O - Open/Closed Principle (OCP)                           │
│      "Open for extension, closed for modification"          │
│      Location: principle2_ocp/                              │
│                                                              │
│  L - Liskov Substitution Principle (LSP)                   │
│      "Subtypes are substitutable for supertypes"            │
│      Location: principle3_lsp/                              │
│                                                              │
│  I - Interface Segregation Principle (ISP)                 │
│      "Clients don't use what they don't need"               │
│      Location: principle4_isp/                              │
│                                                              │
│  D - Dependency Inversion Principle (DIP)                  │
│      "Depend on abstractions, not concrete classes"         │
│      Location: principle5_dip/                              │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

## 📁 File Organization

```
checkout-kata/
│
├── 📖 DOCUMENTATION
│   ├── README.md                    ← Start after quick start
│   ├── QUICKSTART.md               ← 👈 START HERE (7-day plan)
│   ├── INDEX.md                    ← Navigation guide
│   ├── FILE_STRUCTURE.md           ← File organization
│   └── COMPLETION_SUMMARY.md       ← Where you are now
│
├── 🏛️ CORE DOMAIN MODELS
│   └── src/main/java/com/example/core/
│       ├── Money.java              ← Value object
│       ├── Product.java            ← Product model
│       ├── CartLine.java           ← Cart line item
│       ├── Cart.java               ← Shopping cart
│       └── Order.java              ← Order aggregate
│
├── 1️⃣ SRP - SINGLE RESPONSIBILITY
│   └── src/main/java/com/example/principle1_srp/
│       ├── violation/
│       │   └── MonolithicCheckout.java       ❌ (7 reasons!)
│       └── compliant/
│           ├── QuoteService.java             ✅ (quotes only)
│           ├── CheckoutService.java          ✅ (orchestrates only)
│           ├── OrderFactory.java             ✅ (creates only)
│           ├── TaxCalculator.java            (interface)
│           ├── DiscountPolicies.java         (interface)
│           ├── PaymentProcessor.java         (interface)
│           ├── InventoryService.java         (interface)
│           ├── OrderRepository.java          (interface)
│           └── ReceiptSender.java            (interface)
│
├── 2️⃣ OCP - OPEN/CLOSED
│   └── src/main/java/com/example/principle2_ocp/
│       ├── violation/
│       │   └── MonolithicDiscountCalculator.java ❌ (must edit!)
│       └── compliant/
│           ├── DiscountPolicy.java           (interface)
│           ├── CompositeDiscountCalculator.java ✅ (never changes!)
│           └── policies/
│               ├── NoDiscount.java           ✅
│               ├── PercentageOff.java        ✅
│               └── Buy2Get1Cheapest.java     ✅ (NEW, no edits!)
│
├── 3️⃣ LSP - LISKOV SUBSTITUTION
│   └── src/main/java/com/example/principle3_lsp/
│       ├── violation/
│       │   ├── DelayedPaymentProcessor.java  ❌ (breaks contract)
│       │   └── PaymentProcessor.java         (interface)
│       └── compliant/
│           ├── PaymentProcessor.java         (contract)
│           ├── PaymentResult.java            (value object)
│           ├── StripePaymentProcessor.java   ✅
│           ├── PayPalPaymentProcessor.java   ✅
│           └── GiftCardPaymentProcessor.java ✅
│
├── 4️⃣ ISP - INTERFACE SEGREGATION
│   └── src/main/java/com/example/principle4_isp/
│       ├── violation/
│       │   ├── CheckoutGateway.java          ❌ (11 methods!)
│       │   └── FakeCheckoutGateway.java      ❌ (bloated test double)
│       └── compliant/
│           ├── PaymentProcessor.java         ✅ (1 method)
│           ├── InventoryService.java         ✅ (1 method)
│           ├── OrderRepository.java          ✅ (2 methods)
│           ├── ReceiptSender.java            ✅ (1 method)
│           ├── FakePaymentProcessor.java     ✅ (tiny test double)
│           ├── FakeInventoryService.java     ✅ (tiny test double)
│           ├── FakeOrderRepository.java      ✅ (tiny test double)
│           └── FakeReceiptSender.java        ✅ (tiny test double)
│
├── 5️⃣ DIP - DEPENDENCY INVERSION
│   └── src/main/java/com/example/principle5_dip/
│       ├── violation/
│       │   └── TightlyCoupledCheckoutService.java ❌ (creates deps)
│       └── compliant/
│           └── LooselySharedCheckoutService.java  ✅ (receives deps)
│
├── 🏭 INFRASTRUCTURE (Implementations)
│   └── src/main/java/com/example/infrastructure/
│       ├── adapters/
│       │   ├── InMemoryInventoryService.java
│       │   ├── InMemoryOrderRepository.java
│       │   ├── EmailReceiptSender.java
│       │   ├── StripePaymentProcessorImpl.java
│       │   ├── PayPalPaymentProcessorImpl.java
│       │   └── TaxCalculators.java
│       └── config/
│           └── AppConfig.java                🔧 COMPOSITION ROOT
│
├── 🎬 DEMO & EXAMPLES
│   ├── demo/
│   │   └── CheckoutDemo.java                 (Run this!)
│   └── tests/
│       ├── CheckoutServiceTests.java
│       ├── DiscountPolicyTests.java
│       └── PaymentProcessorSubstitutabilityTests.java
│
└── pom.xml                           (Maven configuration)
```

## 🔄 Dependency Flow Diagram

### ❌ VIOLATION (DIP)
```
TightlyCoupledCheckoutService
         │
         ├─→ new InMemoryInventory()    (concrete)
         ├─→ new StripePaymentProcessor()  (concrete)
         └─→ new InMemoryOrderRepository() (concrete)

PROBLEM: Tightly coupled, can't swap implementations
```

### ✅ COMPLIANT (DIP)
```
                AppConfig (Composition Root)
                     │
        ┌────────────┼────────────┐
        │            │            │
        ▼            ▼            ▼
InventoryService PaymentProcessor OrderRepository
      │                │              │
      └────────────────┼──────────────┘
                       │
                       ▼
       LooselySharedCheckoutService
       
BENEFIT: Loosely coupled, easy to swap implementations!
```

## 🔗 How SOLID Principles Work Together

```
┌──────────────────────────────────────────────────────────────┐
│ Start: Code is messy and hard to change                      │
└──────────────────────────────────────────────────────────────┘
                           │
                           ▼
               Apply SRP (Single Responsibility)
               "Split concerns into separate classes"
                           │
                           ▼
        ┌──────────────────────────────────────┐
        │ Now: Classes are focused            │
        │ Problem: Hard to extend              │
        └──────────────────────────────────────┘
                           │
                           ▼
            Apply OCP (Open/Closed)
            "Use interfaces for extension"
                           │
                           ▼
        ┌──────────────────────────────────────┐
        │ Now: Can add new types               │
        │ Problem: Implementations differ       │
        └──────────────────────────────────────┘
                           │
                           ▼
         Apply LSP (Liskov Substitution)
         "All implementations respect contract"
                           │
                           ▼
        ┌──────────────────────────────────────┐
        │ Now: All are interchangeable         │
        │ Problem: Interfaces too fat           │
        └──────────────────────────────────────┘
                           │
                           ▼
       Apply ISP (Interface Segregation)
       "Keep interfaces focused and small"
                           │
                           ▼
        ┌──────────────────────────────────────┐
        │ Now: Interfaces are clean             │
        │ Problem: Tightly coupled to concrete  │
        └──────────────────────────────────────┘
                           │
                           ▼
         Apply DIP (Dependency Inversion)
         "Depend on abstractions, not concrete"
                           │
                           ▼
┌──────────────────────────────────────────────────────────────┐
│ Result: Code is clean, flexible, testable, and maintainable! │
└──────────────────────────────────────────────────────────────┘
```

## 📚 Learning Progression

```
WEEK 1
┌─────────────────────────────────────────────────────┐
│ Day 1: Read Core Models (Product, Cart, Order)    │
│ Day 2: Learn SRP (one class = one reason)         │
│ Day 3: Learn OCP (extend without modification)    │
│ Day 4: Learn LSP (implementations are swappable)  │
│ Day 5: Learn ISP (lean interfaces)                │
│ Day 6: Learn DIP (depend on abstractions)         │
│ Day 7: Run demo, see it all work!                 │
└─────────────────────────────────────────────────────┘
          ↓
WEEK 2
┌─────────────────────────────────────────────────────┐
│ Try Easy Exercises (30 min each):                  │
│ - Add FixedAmountDiscount (OCP)                    │
│ - Swap to PayPal (DIP)                             │
│                                                     │
│ Try Medium Exercises (1-2 hours):                  │
│ - Add SMS Receipt Sender (ISP)                     │
│ - Create FileBasedRepository (DIP)                 │
└─────────────────────────────────────────────────────┘
          ↓
WEEK 3
┌─────────────────────────────────────────────────────┐
│ Try Advanced Exercises (2-3 hours):                │
│ - Add VolumeDiscount (OCP)                         │
│ - Create ApplePayProcessor (LSP)                   │
│ - Refactor your own code!                          │
└─────────────────────────────────────────────────────┘
```

## 🎯 Violation vs Compliant Comparison

```
╔════════════════╦════════════════════════════════════════════════════════╗
║ Principle      ║ Violation              │ Compliant                     ║
╠════════════════╬════════════════════════════════════════════════════════╣
║ SRP            ║ MonolithicCheckout     │ QuoteService                  ║
║                ║ (7 reasons to change)  │ CheckoutService               ║
║                ║                        │ OrderFactory                  ║
║                ║ ❌ Hard to test        │ ✅ Easy to test              ║
║                ║ ❌ Hard to change      │ ✅ Easy to change            ║
╠════════════════╬════════════════════════════════════════════════════════╣
║ OCP            ║ Monolithic             │ Composite                     ║
║                ║ DiscountCalculator     │ DiscountCalculator            ║
║                ║ (Must edit to extend)  │ (Use DiscountPolicy)          ║
║                ║ ❌ 11 if statements    │ ✅ Composable list            ║
║                ║ ❌ Hard to add types   │ ✅ Easy to add types         ║
╠════════════════╬════════════════════════════════════════════════════════╣
║ LSP            ║ Delayed                │ Stripe, PayPal               ║
║                ║ PaymentProcessor       │ GiftCard Payment             ║
║                ║ (Breaks contract)      │ (All respect contract)       ║
║                ║ ❌ Payment is delayed  │ ✅ Immediate result          ║
║                ║ ❌ Not substitutable   │ ✅ All interchangeable       ║
╠════════════════╬════════════════════════════════════════════════════════╣
║ ISP            ║ CheckoutGateway        │ PaymentProcessor (1)         ║
║                ║ (11 methods)           │ InventoryService (1)         ║
║                ║                        │ OrderRepository (2)          ║
║                ║ ❌ Huge test double    │ ✅ Tiny test double         ║
║                ║ ❌ 11 unused methods   │ ✅ No unused methods        ║
╠════════════════╬════════════════════════════════════════════════════════╣
║ DIP            ║ TightlyCoupled         │ LooselyShared                 ║
║                ║ CheckoutService        │ CheckoutService              ║
║                ║ (Creates dependencies) │ (Receives dependencies)      ║
║                ║ ❌ Hard-wired to impl  │ ✅ Uses AppConfig            ║
║                ║ ❌ Can't swap          │ ✅ Easy to swap              ║
╚════════════════╩════════════════════════════════════════════════════════╝
```

## 🔄 Real-World Analogies

```
┌─────────────────────────────────────────────────────────────┐
│ SRP - SINGLE RESPONSIBILITY                                 │
├─────────────────────────────────────────────────────────────┤
│ ❌ School: One teacher who teaches, cleans, cooks, manages  │
│ ✅ School: Teacher teaches, janitor cleans, cook cooks      │
│ "Each person has ONE job"                                   │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│ OCP - OPEN/CLOSED                                           │
├─────────────────────────────────────────────────────────────┤
│ ❌ Car: Modify engine for each new fuel type                │
│ ✅ Car: Engine accepts any fuel (gas, diesel, electric)     │
│ "Open for new fuels, closed for engine modifications"       │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│ LSP - LISKOV SUBSTITUTION                                   │
├─────────────────────────────────────────────────────────────┤
│ ❌ Car rental: Gives you cars OR boats (sometimes!)         │
│ ✅ Car rental: Always gives you a car (different models)    │
│ "All subtypes behave like the base type"                    │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│ ISP - INTERFACE SEGREGATION                                 │
├─────────────────────────────────────────────────────────────┤
│ ❌ Outlet: One outlet for lights/fans/ovens/AC              │
│ ✅ Outlets: Separate outlets for each device type           │
│ "Small, specific interfaces beat big, general ones"         │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│ DIP - DEPENDENCY INVERSION                                  │
├─────────────────────────────────────────────────────────────┤
│ ❌ Engine: Hard-wired directly to gas pump                  │
│ ✅ Engine: Fuel inlet (works with any fuel pump)            │
│ "Depend on abstraction, not concrete implementation"        │
└─────────────────────────────────────────────────────────────┘
```

## 🎓 Quick Reference

```
SRP  → Split responsibilities across classes
OCP  → Use interfaces to add new behavior
LSP  → Ensure implementations are substitutable
ISP  → Keep interfaces lean and focused
DIP  → Depend on abstractions, not concrete classes

When you apply all 5:
→ Code is flexible
→ Code is testable
→ Code is maintainable
→ Code is extensible
→ Code is beautiful 🎨
```

## 📍 Where to Start

```
START HERE
    │
    ▼
1. Read QUICKSTART.md (10 min)
    │
    ▼
2. Read this visual guide (5 min)
    │
    ▼
3. Look at core domain models (15 min)
    │
    ▼
4. Pick ONE principle
    │
    ▼
5. Read violation example
    │
    ▼
6. Read compliant example
    │
    ▼
7. Look at tests
    │
    ▼
8. Run demo
    │
    ▼
9. Try exercise
    │
    ▼
10. Move to next principle
    │
    ▼
MASTERY! 🎉
```

---

**Ready to start?** Open `QUICKSTART.md` and follow the 7-day plan! 🚀
