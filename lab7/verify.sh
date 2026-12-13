#!/usr/bin/env bash
# Проверки исходников, независимо от заполнения личных данных.
set -euo pipefail
export LC_ALL=C.UTF-8
cd -- "$(dirname -- "$0")"
for source in Hello.java TariffBefore.java FactoryBefore.java ObserverBefore.java ContainerFactoryBefore.java ContainerObserverBefore.java; do
  java "$source"
done
for source in TariffAfter.java FactoryAfter.java ObserverAfter.java; do
  output=$(java "$source")
  printf '%s\n' "$output"
  if grep -Fq '[FAIL]' <<< "$output" || [ "$(grep -Fc '[OK]' <<< "$output")" -lt 3 ]; then
    echo "Ошибка: $source" >&2
    exit 1
  fi
done
for diagram in strategy.puml factory.puml observer.puml; do
  test -s "$diagram"
done
printf '\nВсе технические проверки пройдены.\n'
