# RoleSelector Plugin

Plugin simples para Spigot/Paper que oferece um painel (GUI) para escolher papéis/roles exclusivos no servidor.

Funcionalidades:
- ~20 roles disponíveis (Anjo, Demônio, Juiz, Ninja, Necromante, Civil, etc.)
- Painel interativo (comando `/roles`)
- Cada role só pode ser escolhida por um jogador de cada vez
- Persistência em `config.yml`

Build:
- Requer Maven e JDK 17
- `mvn package -DskipTests` produzirá `target/roles-plugin-1.0.0.jar`

Instalação:
- Coloque o JAR gerado em `plugins/` do seu servidor Spigot/Paper
- Inicie o servidor
- Use `/roles` para abrir o painel (permissão `roles.open`)

Comandos (administrador):
- `/role give <player> <role>` — atribui role a um jogador (perm `roles.admin`)
- `/role remove <player|role>` — remove role por jogador ou por role (perm `roles.admin`)
- `/role list` — lista roles e seus titulares
- `/role info <role>` — mostra info de um role

Observações:
- As atribuições são mantidas entre logins (o plugin salva o último nome conhecido do titular). Se quiser mudar esse comportamento, edite `RolePlugin#onQuit` ou `RoleManager`.
