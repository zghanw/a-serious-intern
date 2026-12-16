#!/bin/bash
# EC2 user data for Folio on Amazon Linux 2023. Runs as root on the instance's first boot:
# installs Docker, fetches the code, generates the database password, and starts the stack.
# Watch it with:  sudo tail -f /var/log/folio-setup.log
# Safe to run again if it stopped halfway:  sudo bash /var/lib/cloud/instance/scripts/part-001
set -euo pipefail
exec > >(tee -a /var/log/folio-setup.log) 2>&1
export HOME=/root # cloud-init may start us without HOME; the docker tools keep their settings there

REPO=https://github.com/zghanw/a-serious-intern.git
APP_DIR=/opt/folio
COMPOSE_VERSION=v5.8.1
BUILDX_VERSION=v0.39.1

echo "== $(date -Is) Folio setup starting"

# 1. Docker. Amazon Linux 2023's docker package has neither the compose nor the buildx plugin
#    (compose needs buildx to build images), so both come from Docker's GitHub releases.
dnf install -y docker git openssl
systemctl enable --now docker

case "$(uname -m)" in
  aarch64) COMPOSE_ARCH=aarch64 BUILDX_ARCH=arm64 ;;
  x86_64) COMPOSE_ARCH=x86_64 BUILDX_ARCH=amd64 ;;
  *) echo "unsupported CPU: $(uname -m)" && exit 1 ;;
esac
PLUGINS=/usr/libexec/docker/cli-plugins
mkdir -p "$PLUGINS"
curl -fsSL --retry 3 -o "$PLUGINS/docker-compose" \
  "https://github.com/docker/compose/releases/download/$COMPOSE_VERSION/docker-compose-linux-$COMPOSE_ARCH"
curl -fsSL --retry 3 -o "$PLUGINS/docker-buildx" \
  "https://github.com/docker/buildx/releases/download/$BUILDX_VERSION/buildx-$BUILDX_VERSION.linux-$BUILDX_ARCH"
chmod +x "$PLUGINS/docker-compose" "$PLUGINS/docker-buildx"
docker compose version
docker buildx version

# 2. Swap: building the Java and Vue images needs more than the instance's 2 GB of memory.
if ! swapon --show | grep -q /swapfile; then
  dd if=/dev/zero of=/swapfile bs=1M count=2048
  chmod 600 /swapfile
  mkswap /swapfile
  swapon /swapfile
  grep -q /swapfile /etc/fstab || echo '/swapfile none swap sw 0 0' >> /etc/fstab
fi

# 3. Code and settings. The password is generated here and never leaves this machine.
#    On a second run keep both: the database volume was created with the first password.
[ -d "$APP_DIR/.git" ] || git clone --depth 1 "$REPO" "$APP_DIR"
cd "$APP_DIR"
umask 077
[ -f .env ] || cat > .env <<ENV
POSTGRES_PASSWORD=$(openssl rand -hex 24)
POSTGRES_DB=folio
POSTGRES_USER=folio
ENV

# 4. Build and start. `restart: unless-stopped` in docker-compose.yml brings it back after a reboot.
docker compose up -d --build
echo "== $(date -Is) Folio is up on port 80"
