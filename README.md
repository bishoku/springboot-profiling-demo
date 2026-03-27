# Spring Boot Profiling Demo

This project demonstrates how to trigger and analyze three common performance issues in Java applications:
1. Memory Leak
2. Thread Blocking
3. Garbage Collection (GC) Pressure

## Build and Run

Inside the project directory, use the Maven wrapper to build and run the application. We'll run it with specific JVM arguments to enable GC logging.

```bash
./mvnw clean package

java "-Xlog:gc*=info:file=gc.log:time,uptime:filecount=5,filesize=10M" -jar target/profiling-demo-0.0.1-SNAPSHOT.jar
```
*Note: Depending on the Java version, the GC logging arguments might differ. The `-Xlog` flags are for Java 9+.*

## Endpoints to Trigger Issues

The application runs on port `8080`.

### 1. Memory Leak
**Endpoint:** `GET /api/leak`
**Command:** `curl http://localhost:8080/api/leak`
**Description:** Each request adds a 10MB chunk of data to a static list. Repeating this will eventually cause an `OutOfMemoryError`.

### 2. Thread Blocking
**Endpoint:** `GET /api/block`
**Command:** `curl http://localhost:8080/api/block`
**Description:** Each request sleeps the thread for 60 seconds inside a synchronized block. If you call this concurrently multiple times, the application's thread pool will exhaust, and new requests will hang.

### 3. GC Pressure
**Endpoint:** `GET /api/gc-pressure`
**Command:** `curl http://localhost:8080/api/gc-pressure`
**Description:** Each request creates 1 million short-lived string objects in a tight loop. This forces frequent Minor GCs and spikes CPU usage.

---

## Profiling and Diagnostics

Before generating dumps, you need to find the JVM Process ID (PID) of the running application.
```bash
jcmd
```
*(Look for `profiling-demo-0.0.1-SNAPSHOT.jar` to find its PID)*

### Getting a Heap Dump
A heap dump is a snapshot of all objects in memory at a given moment. It's useful for analyzing memory leaks (e.g., using Eclipse MAT or VisualVM).

**Using jcmd:**
```bash
jcmd <PID> GC.heap_dump heapdump.hprof
```

**Using jmap:**
```bash
jmap -dump:format=b,file=heapdump.hprof <PID>
```

### Getting a Thread Dump
A thread dump shows the exact state of every thread in the JVM, which is essential for diagnosing deadlocks or blocked threads.

**Using jcmd:**
```bash
jcmd <PID> Thread.print > threaddump.txt
```

**Using jstack:**
```bash
jstack <PID> > threaddump.txt
```

### Writing and Reading GC Logs
GC logging is enabled via JVM flags at startup (as shown in the **Build and Run** section). The logs are written to the `gc.log` file in the application directory.

**Analyzing GC Logs:**
You can review `gc.log` manually in a text editor to see pause times and GC cycle frequency. Alternatively, you can use specialized tools like:
- **GCEasy** (https://gceasy.io/) - A web-based analysis tool.
- **GCViewer** - A desktop application that visualizes GC logs.

By tailing the log file during the GC Pressure test, you can see the GC activity spike:
```bash
tail -f gc.log
```
