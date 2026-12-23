# Publicarea aplicației

Aplicația rulează pe un server Contabo cu Ubuntu 24.04, cu Docker Compose. Caddy primește
vizitatorii prin HTTPS și îi trimite la aplicație (D-015). Adresa publică e în
[deploy/Caddyfile](../deploy/Caddyfile). Aici nu se scriu parole.

```text
browser → Caddy (porturile 80 și 443) → web (127.0.0.1:3000) → db ← worker ← sursele de date
```

Din internet se ajunge doar la porturile 22 (administrare), 80 și 443.

## Prima instalare

Ca `root`, pe server:

```bash
apt update && apt -y upgrade
apt -y install docker.io docker-compose-v2 caddy ufw git unattended-upgrades

# Firewall
ufw allow 22/tcp && ufw allow 80/tcp && ufw allow 443/tcp && ufw --force enable

# Intrare doar cu cheia. Întâi verifică, din alt terminal, că intri cu ea.
echo 'PasswordAuthentication no' > /etc/ssh/sshd_config.d/00-doar-cheia.conf
sshd -t && systemctl reload ssh

# Aplicația
git clone https://github.com/NeneaTantiUwU/Calitatea-Aerului.git /srv/calitatea-aerului
cd /srv/calitatea-aerului
cp .env.example .env && chmod 600 .env
sed -i "s/^POSTGRES_PASSWORD=.*/POSTGRES_PASSWORD=$(openssl rand -hex 24)/" .env
docker compose up -d --build

# Adresa publică și certificatul HTTPS
cp deploy/Caddyfile /etc/caddy/Caddyfile && systemctl reload caddy
```

## Versiune nouă

Doar din `main`, după un PR cu testele trecute:

```bash
cd /srv/calitatea-aerului
git pull --ff-only
docker compose up -d --build
```

Migrările rulează singure, înainte de server și de worker. Apoi, de pe laptop:

```bash
scripts/smoke.sh https://aer-cluj.duckdns.org
```

## Dacă versiunea nouă nu merge

```bash
git switch --detach <ultimul commit bun>
docker compose up -d --build
```

Migrările nu se dau înapoi. După reparare: `git switch main`, apoi pașii de la „Versiune nouă”.

## Mutarea datelor pe alt server

Pe serverul vechi se oprește colectarea, ca să nu se piardă valori: `docker compose stop worker`.
Pe cel nou pornește doar baza de date goală: `docker compose up -d --wait db`. Apoi datele trec
direct dintr-o parte în alta, fără fișier intermediar:

```bash
docker compose exec -T db pg_dump -U postgres -Fc calitatea_aerului |
  ssh root@server-nou 'cd /srv/calitatea-aerului &&
    docker compose exec -T db pg_restore -U postgres -d calitatea_aerului --exit-on-error'
```

Compară numărul de rânduri din `measurements` pe ambele servere, apoi pornește restul pe cel nou.

## Verificări

```bash
docker compose ps
docker compose logs --tail 50 worker
journalctl -u caddy -n 50
```
