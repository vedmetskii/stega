alias b := build
alias d := dist
alias r := run
alias t := test
alias c := check

_default:
  just --list

[doc("Сборка проекта в jar")]
build:
  ./gradlew shadowJar

[doc("Сборка проекта всего проекта в zip папку")]
dist:
  ./gradlew build

[doc("Запуск проекта")]
run:
  ./gradlew run

[doc("Запуск тестов")]
test:
  ./gradlew test

[doc("Запуск проверок")]
check:
  ./gradlew check

[doc("Сборка документации")]
doc:
  ./gradlew javadoc
