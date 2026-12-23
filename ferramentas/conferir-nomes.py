#!/usr/bin/env python3
"""Confere os nomes dos arquivos do repositório pelo guia de nomenclatura (luannesi/especificacoes-software).

Uso: python3 ferramentas/conferir-nomes.py [pasta-do-repositorio]
Falha e lista os arquivos fora do padrão. As exceções são só os nomes que uma linguagem ou ferramenta exige.
"""
import re
import subprocess
import sys

PALAVRAS = r"[a-z0-9]+(?:-[a-z0-9]+){1,4}"  # 2 a 5 palavras em minúsculas, sem acento
EXTENSAO = r"(?:\.[a-z0-9]+)+"
EVERGREEN = re.compile(rf"{PALAVRAS}{EXTENSAO}")
TEMPORAL = re.compile(
    r"\d{4}-(?:0[1-9]|1[0-2])-(?:0[1-9]|[12]\d|3[01])_(?:[A-Z][A-Z0-9]{1,5}_(?:(?!000)\d{3}_)?)?"
    rf"{PALAVRAS}(?:_v(?!00)\d{{2}}(?:_(?:APROVADO|OFICIAL))?)?{EXTENSAO}"
)
ADR = re.compile(rf"\d{{4}}-{PALAVRAS}\.md")

# Nomes lidos por GitHub, Git, Gradle, Android, Claude ou bibliotecas de teste.
IMPOSTOS = {
    "README.md", "CHANGELOG.md", "CONTRIBUTING.md", "LICENSE", "CLAUDE.md", "AGENTS.md", "pull_request_template.md",
    "AndroidManifest.xml", "build.gradle.kts", "settings.gradle.kts", "gradle.properties", "gradlew", "gradlew.bat",
    "libs.versions.toml", "gradle-wrapper.jar", "gradle-wrapper.properties", "robolectric.properties",
}
# Recursos do Android só aceitam a-z, 0-9 e _; os esquemas do Room têm o número da versão como nome.
PASTAS = re.compile(r"(?:^|/)(?:src/[^/]+/res|schemas)/")
# Em Kotlin e Java, o arquivo leva o nome da classe.
CODIGO = re.compile(r"[A-Z][A-Za-z0-9]*\.(?:kt|java)")


def valido(caminho: str) -> bool:
    nome = caminho.rsplit("/", 1)[-1]
    if nome in IMPOSTOS or nome.startswith(".") or PASTAS.search(caminho) or CODIGO.fullmatch(nome):
        return True
    if "/adr/" in f"/{caminho}" and ADR.fullmatch(nome):
        return True
    return bool(EVERGREEN.fullmatch(nome) or TEMPORAL.fullmatch(nome))


def main() -> int:
    raiz = sys.argv[1] if len(sys.argv) > 1 else "."
    lista = subprocess.run(["git", "-C", raiz, "ls-files", "-z"], check=True, capture_output=True).stdout.decode()
    arquivos = [a for a in lista.split("\0") if a]
    ruins = [a for a in arquivos if not valido(a)]
    for a in ruins:
        print(f"Fora do guia de nomes: {a}")
    if not ruins:
        print(f"{len(arquivos)} arquivos no padrão de nomes")
    return 1 if ruins else 0


if __name__ == "__main__":
    sys.exit(main())
