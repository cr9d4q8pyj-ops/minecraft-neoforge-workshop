#!/usr/bin/env python3
"""Compile and run the geometry regression against both actual mod JARs."""
from pathlib import Path
import json
import os
import shutil
import subprocess

root = Path(__file__).resolve().parents[1]
original = root / 'effortlessbuilding-4.2+1.21.1.jar'
patched = root / 'sphere-fix/build/libs/effortlessbuilding-neoforge-1.21.1-4.2-spherefix.1.jar'
classes = root / 'sphere-fix/build/geometry-tests'
classes.mkdir(parents=True, exist_ok=True)
source = root / 'tests/SphereGeometryRegression.java'

java_home = os.environ.get('JAVA_HOME')
bundled = root.parent / '.tools/jdk-21/Contents/Home'
if java_home:
    java = str(Path(java_home) / 'bin/java')
    javac = str(Path(java_home) / 'bin/javac')
elif (bundled / 'bin/java').exists():
    java, javac = str(bundled / 'bin/java'), str(bundled / 'bin/javac')
else:
    java, javac = shutil.which('java'), shutil.which('javac')
if not java or not javac:
    raise SystemExit('Install JDK 21 and set JAVA_HOME.')

sdk_candidates = [root / 'sphere-fix/build/moddev/artifacts/neoforge-21.1.267.jar',
                  root.parent / 'build/moddev/artifacts/neoforge-21.1.267.jar']
sdk = next((p for p in sdk_candidates if p.exists()), None)
if sdk is None or not patched.exists():
    raise SystemExit('Build the sphere fix first with build-sphere-fix.sh.')
cache_candidates = [Path(os.environ['GRADLE_USER_HOME'])] if os.environ.get('GRADLE_USER_HOME') else []
cache_candidates += [root.parent / '.gradle-user-home', Path.home() / '.gradle']
cache = next((p / 'caches/modules-2/files-2.1' for p in cache_candidates
              if (p / 'caches/modules-2/files-2.1').exists()), None)
if cache is None:
    raise SystemExit('Gradle dependency cache not found.')
libraries = [sdk, *sorted(p for p in cache.rglob('*.jar') if 'slf4j-simple' not in p.parts)]
def classpath(jar):
    return os.pathsep.join(map(str, [jar, classes, *libraries]))

subprocess.run([javac, '--release', '21', '-proc:none', '-encoding', 'UTF-8',
                '-classpath', classpath(patched), '-d', str(classes), str(source)], check=True)
results = {}
for label, jar in [('official_4.2', original), ('spherefix_1', patched)]:
    result = subprocess.run([java, '-classpath', classpath(jar), 'SphereGeometryRegression'],
                            capture_output=True, text=True)
    results[label] = {'exit_code': result.returncode, 'stdout': result.stdout.strip(), 'stderr': result.stderr.strip()}
    if label == 'official_4.2':
        if result.returncode == 0 or 'XZ radius symmetry' not in result.stderr:
            raise SystemExit('Expected official 4.2 symmetry regression was not reproduced.')
        print('Official 4.2: reproduced the expected X/Z symmetry failure.')
    else:
        if result.returncode:
            raise SystemExit(result.stdout + result.stderr)
        print(result.stdout.strip())
(root / 'GEOMETRY_TEST_RESULT.json').write_text(json.dumps(results, ensure_ascii=False, indent=2) + '\n')
