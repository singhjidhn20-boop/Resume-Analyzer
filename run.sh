#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

PORT="${PORT:-8080}"

javac -cp "lib/postgresql-42.7.7.jar" ResumeAnalyzer.java Candidate.java Job.java BasicResumeAnalyzer.java JobEligibilityChecker.java PostgreSQLRepository.java ResumeServer.java
export PORT
java -cp ".:lib/postgresql-42.7.7.jar" ResumeServer
