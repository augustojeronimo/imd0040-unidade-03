#!/bin/sh
set -eu
mkdir -p out
javac -encoding UTF-8 -d out src/br/ufrn/imd/reuso/*.java
exec java -cp out br.ufrn.imd.reuso.Main "$@"
