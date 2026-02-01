package org.example;
/*
==========================
Singleton Design Patterns
==========================

1. EAGER INITIALIZATION
   Pros:
     - Simple and easy to implement.
     - Thread-safe by default (instance created during class loading).
     - No synchronization overhead.
   Cons:
     - Instance created even if never used (no lazy loading).
     - May waste resources for heavy objects.
     - Not safe against reflection or serialization attacks.
   Use When:
     - The singleton is lightweight and always required at startup.

--------------------------------------------------

2. LAZY INITIALIZATION (Non-thread-safe)
   Pros:
     - Lazy loading (instance created only when needed).
     - Simple logic and easy to read.
   Cons:
     - Not thread-safe; multiple instances possible under race conditions.
     - Not safe against reflection or serialization.
   Use When:
     - Single-threaded or controlled environments.

--------------------------------------------------

3. SYNCHRONIZED METHOD SINGLETON
   Pros:
     - Thread-safe.
     - Lazy initialization.
   Cons:
     - Synchronization overhead on every call (performance hit).
     - Vulnerable to reflection and serialization.
   Use When:
     - Multi-threaded environment where performance is not critical.

--------------------------------------------------

4. DOUBLE-CHECKED LOCKING SINGLETON
   Pros:
     - Thread-safe and lazy.
     - High performance after first initialization (minimal locking).
   Cons:
     - Slightly complex to implement correctly.
     - Still vulnerable to reflection and serialization.
   Use When:
     - Multi-threaded systems requiring lazy initialization and speed.

--------------------------------------------------

5. STATIC INNER CLASS (Bill Pugh Singleton)
   Pros:
     - Thread-safe (JVM class loading guarantees one-time init).
     - Lazy initialization without synchronization.
     - Clean and efficient approach.
   Cons:
     - Not inherently safe from reflection or serialization.
   Use When:
     - General-purpose, thread-safe singleton.
     - Best practical pattern for most use cases.

--------------------------------------------------

6. ENUM SINGLETON
   Pros:
     - Simplest and most robust singleton in Java.
     - Thread-safe by JVM design.
     - Serialization-proof and reflection-proof.
   Cons:
     - Cannot extend other classes (enums extend java.lang.Enum).
     - Less flexible syntax for complex initialization logic.
   Use When:
     - You need a bulletproof singleton (e.g., configuration manager, logger).

--------------------------------------------------

7. SERIALIZATION-SAFE SINGLETON (with readResolve)
   Pros:
     - Ensures same instance on deserialization.
   Cons:
     - Requires extra boilerplate (readResolve method).
     - Not protected against reflection by default.
   Use When:
     - Singleton must be serializable without breaking pattern.

--------------------------------------------------

REFLECTION & SERIALIZATION SAFETY SUMMARY:
------------------------------------------
| Pattern                | Reflection Safe | Serialization Safe |
|------------------------ |----------------|--------------------|
| Eager Initialization    | No             | No                 |
| Lazy Initialization     | No             | No                 |
| Synchronized Method     | No             | No                 |
| Double-Checked Locking  | No             | No                 |
| Static Inner Class      | No             | No                 |
| Enum Singleton          | Yes            | Yes                |
| readResolve Variant     | No             | Yes                |

--------------------------------------------------

RECOMMENDATIONS:
----------------
- Always needed, lightweight singleton  → Eager Initialization
- Lazy and single-threaded              → Lazy Initialization
- Lazy and thread-safe                  → Static Inner Class
- Lazy, high-performance multi-threaded → Double-Checked Locking
- Fully safe (reflection + serialization) → Enum Singleton

*/


//lazy initialization
//public class Singleton {
//    public static Singleton instance;
//    private Singleton() {}
//    public Singleton getInstance() {
//        if (instance == null) {
//            instance = new Singleton();
//        }
//        return instance;
//    }
//}

//eager initialization

//public class Singleton {
//    public static final Singleton instance = new Singleton();
//
//    private Singleton() {}
//
//    public static Singleton getInstance() {
//        return instance;
//    }
//}

//thread safe initialization
//public class Singleton {
//    public static Singleton instance;
//    private Singleton() {}
//    public static synchronized Singleton getInstance() {
//        if (instance == null) {
//            instance = new Singleton();
//        }
//        return instance;
//    }
//}

//double-checked lock initialization
//public class Singleton {
//    public static volatile Singleton instance;
//    private Singleton() {}
//    public static Singleton getInstance() {
//        if (instance == null) {
//            synchronized (Singleton.class){
//                if (instance == null) {
//                instance = new Singleton();
//                }
//            }
//        }
//        return instance;
//    }
//}

//enum singleton
//public enum Singleton{
//    INSTANCE;
//}

//bill-pugh
//public class Singleton{
//
//    private Singleton(){}
//
//    private static class StaticHelper{
//        private static final Singleton instance = new Singleton();
//    }
//
//    public static Singleton getInstance(){
//        return StaticHelper.instance;
//    }
//}

//static block initialization
//public class Singleton {
//    public static Singleton instance;
//
//    private Singleton() {}
//
//    static{
//        instance = new Singleton();
//    }
//    public static Singleton getInstance() {
//        return instance;
//    }
//}