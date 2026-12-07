_default:
  just --list

build:
  gradle jar

run:
  gradle run

test:
  gradle test

check:
  gradle check
