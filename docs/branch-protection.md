# Proteção da branch `main`

Regra: todo código entra na `main` via Pull Request, com CI verde. Ninguém
(nem o mentor) commita direto na `main`.

## Status atual: por convenção, não por bloqueio do GitHub

Branch protection rules (as configurações abaixo) exigem **GitHub Pro/Team**
em repositório privado — no plano Free elas só funcionam em repositório
público. Como `rift-tracker` é privado e só tem dois colaboradores, decidimos
por enquanto **não** pagar por isso nem tornar o repo público: a regra vale
por combinado, registrada aqui e no [CONTRIBUTING.md](../CONTRIBUTING.md),
não por um bloqueio técnico do GitHub.

Na prática: dá pra fazer push direto na `main` se alguém quiser, mas o
combinado é sempre passar por PR com o CI verde. Se algum dia o risco disso
crescer (mais colaboradores, por exemplo), revisite esta página — as
instruções abaixo continuam válidas, só faltando tornar o repo público ou
assinar o Pro.

## Como ativar (quando fizer sentido)

1. No repositório, vá em **Settings → Branches**.
2. Em "Branch protection rules", clique em **Add rule**.
3. Em "Branch name pattern", digite `main`.
4. Marque:
   - **Require a pull request before merging**
     - **Require approvals**: 1
   - **Require status checks to pass before merging**
     - Marque os 4 jobs do CI: `ktlint`, `detekt`, `assembleDebug`,
       `testDebugUnitTest` (os nomes aparecem na lista depois que o CI rodar
       ao menos uma vez em algum PR)
     - **Require branches to be up to date before merging**
   - **Do not allow bypassing the above settings** (para valer também para
     admins)
5. Deixe **Allow force pushes** e **Allow deletions** desmarcados.
6. Salve a regra.

Equivalente via `gh` CLI, se preferir linha de comando:

```bash
gh api repos/{owner}/{repo}/branches/main/protection \
  --method PUT \
  -f required_status_checks[strict]=true \
  -f required_status_checks[contexts][]=ktlint \
  -f required_status_checks[contexts][]=detekt \
  -f required_status_checks[contexts][]=assembleDebug \
  -f required_status_checks[contexts][]=testDebugUnitTest \
  -f enforce_admins=true \
  -f required_pull_request_reviews[required_approving_review_count]=1 \
  -f restrictions=null
```

