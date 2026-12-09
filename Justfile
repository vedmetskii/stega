alias b := build
alias d := dist
alias r := run
alias t := test
alias c := check

_default:
  just --list

[doc("Сборка проекта в jar")]
build:
  gradle jar

[doc("Сборка проекта всего проекта в zip папку")]
dist:
  gradle build

[doc("Запуск проекта")]
run:
  gradle run

[doc("Запуск тестов")]
test:
  gradle test

[doc("Запуск проверок")]
check:
  gradle check
