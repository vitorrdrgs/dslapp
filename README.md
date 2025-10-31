Este guia explica como **criar**, **editar**, **listar/visualizar** scripts `.dsl` e como **executar** um script via CLI do projeto.  
Funciona em **Windows (PowerShell/cmd)**, **Linux** e **macOS**.

> **Padrão de diretório**: Por padrão, todos os scripts ficam em `scripts/`.  
> Você pode trocar esse diretório com `--scripts-dir <caminho>`.

---

## Sumário
- [Pré-requisitos](#pré-requisitos)
- [Build do projeto](#build-do-projeto)
- [Flags de CLI](#flags-de-cli)
- [Criar script](#criar-script)
- [Editar script](#editar-script)
- [Listar e visualizar scripts](#listar-e-visualizar-scripts)
- [Executar um script a partir de um arquivo](#executar-um-script-a-partir-de-um-arquivo)
- [Executar código direto (inline)](#executar-código-direto-inline)
- [Usando um diretório de scripts diferente](#usando-um-diretório-de-scripts-diferente)
- [Códigos de saída e erros comuns](#códigos-de-saída-e-erros-comuns)
- [Dicas para Tauri / integração](#dicas-para-tauri--integração)

---

## Pré-requisitos
- **Java 17+**
- **Maven** (`mvn`) disponível no PATH

Verificar:
```bash
java -version
mvn -version
```

## Build do projeto
Na pasta do projeto (onde está o `pom.xml`):
```bash
mvn -q -DskipTests package
```
O artefato fica em `target/dslapp-1.0-SNAPSHOT.jar` (ajuste o nome caso sua versão mude).

---

## Flags de CLI
- `--script-create <nome>`: cria um arquivo `.dsl` em `scripts/` (ou no dir fornecido com `--scripts-dir`)
- `--script-edit <nome>`: sobrescreve o conteúdo de um script existente
- `--script-view [<nome>]`: sem nome → lista todos os scripts; com nome → imprime o conteúdo
- `--content <texto>`: define o conteúdo (para create/edit)
- `--from-file <caminho>`: usa o conteúdo de um arquivo existente (para create/edit)
- `--scripts-dir <dir>`: muda a pasta padrão (`scripts/`)

> **Nome do script** aceita apenas: letras, números, `.`, `_`, `-`. A extensão `.dsl` é adicionada automaticamente se ausente.

---

## Criar script
### Windows (PowerShell)
```powershell
java -jar target/dslapp-1.0-SNAPSHOT.jar --script-create meu_primeiro --content "number x=2; print x;"
```
ou a partir de um arquivo existente:
```powershell
java -jar target/dslapp-1.0-SNAPSHOT.jar --script-create hello --from-file examples/hello.dsl
```

### Linux/macOS
```bash
java -jar target/dslapp-1.0-SNAPSHOT.jar --script-create meu_primeiro --content "number x=2; print x;"
java -jar target/dslapp-1.0-SNAPSHOT.jar --script-create hello --from-file examples/hello.dsl
```

**Saída (JSON):**
```json
{"status":"created","file":"scripts/hello.dsl"}
```

---

## Editar script
Sobrescreve todo o conteúdo do arquivo:
```bash
java -jar target/dslapp-1.0-SNAPSHOT.jar --script-edit hello --content "print 123;"
# ou
java -jar target/dslapp-1.0-SNAPSHOT.jar --script-edit hello --from-file examples/hello.dsl
```

**Saída (JSON):**
```json
{"status":"updated","file":"scripts/hello.dsl"}
```

---

## Listar e visualizar scripts
**Listar todos** os `.dsl` do diretório de scripts:
```bash
java -jar target/dslapp-1.0-SNAPSHOT.jar --script-view
```
**Saída (JSON):**
```json
{"scripts":["hello.dsl","meu_primeiro.dsl"]}
```

**Mostrar conteúdo** de um script específico:
```bash
java -jar target/dslapp-1.0-SNAPSHOT.jar --script-view hello
```

---

## Executar um script a partir de um arquivo
Para rodar um arquivo `.dsl` (ex.: um que você criou em `scripts/` ou em `examples/`):
```bash
java -jar target/dslapp-1.0-SNAPSHOT.jar --file scripts/hello.dsl
# ou
java -jar target/dslapp-1.0-SNAPSHOT.jar --file examples/hello.dsl
```

---

## Executar código direto (inline)
Você também pode passar o código direto via `--eval`:
```bash
java -jar target/dslapp-1.0-SNAPSHOT.jar --eval "number x=2; print x;"
```

---

## Usando um diretório de scripts diferente
Se quiser salvar/listar em outra pasta, use `--scripts-dir`:
```bash
java -jar target/dslapp-1.0-SNAPSHOT.jar --scripts-dir "C:/meus-scripts" --script-create teste --content "print 42;"
java -jar target/dslapp-1.0-SNAPSHOT.jar --scripts-dir "C:/meus-scripts" --script-view
java -jar target/dslapp-1.0-SNAPSHOT.jar --scripts-dir "./outros" --script-edit teste --content "print 99;"
```

---

## Códigos de saída e erros comuns
- **0**: sucesso
- **≠ 0**: falha
  - `Script already exists`: já existe ao criar
  - `Script not found`: não existe ao editar/visualizar
  - `Invalid script name`: nome fora do padrão permitido
  - `Missing argument ...`: faltou parâmetro obrigatório

---
