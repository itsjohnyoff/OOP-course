# Lab 3 – The Car Station

A Java 21 program that reads cars and sends them to stations from a config file. The same config controls the log level, format, and destinations.

## Run it

From this folder, with Java 21 and Maven available:

```powershell
mvn -q compile exec:java "-Dexec.args=examples/stations-good.conf"
mvn -q exec:java "-Dexec.args=examples/stations-broken.conf"
mvn -q exec:java "-Dexec.args=examples/stations-json.conf"
```

In IntelliJ, open this folder as a Maven project. Run `lab3.app.Main` with `examples/stations-good.conf` in **Program arguments** and this folder as the working directory.

The examples include the course generator's data for seed 42 with five broken cars. The good and JSON configurations should report 30 served, 5 rejected and 0 unserved. The broken configuration skips three bad station entries and reports cars that have nowhere to go. The JSON config uses the two-stack queue and writes JSON logs to `examples/json-stations.log` on a background thread. The last console line is the summary in all three runs.

Input and log paths are relative to the config file. JSON input must use valid JSON syntax. If `log.sinks` includes `file` and `log.file` is missing, the log goes to `app.log` next to the config. To print a seed, set `seed` in the config or keep the generator's `stats.json` next to the input. The program only reads the seed from that file and counts the cars itself.

## Try a different seed

Download `py/generator.py` from the [course generator folder](https://github.com/domeeno/oo-live-coding/tree/main/h03-car-service-generators). Run it from a separate folder with a copy of the desired config.

```powershell
python .\generator.py --seed 7 --chaos 10 --format lines
```

Use `--format json` with the JSON config. Compare the program's last line with the generated `stats.json`. The program also prints `SERVED` and `UNSERVED`.

Run the small checks for queues, routing and logging:

```powershell
mvn -q test-compile exec:java "-Dexec.mainClass=lab3.app.LabChecks" "-Dexec.classpathScope=test"
```
