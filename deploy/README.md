# Deploying Folio to AWS EC2 (by hand, in the console)

One small server runs the same `docker-compose.yml` as a laptop does: Caddy (HTTPS), nginx, Spring Boot
and Postgres in four containers. Only ports 80 and 443 are open. There is no SSH key and no open SSH port;
you reach the server through AWS Systems Manager **Session Manager** in the browser.

| | |
|---|---|
| Region | Asia Pacific (Sydney) `ap-southeast-2` |
| Instance | `t4g.small` (2 vCPU Graviton, 2 GiB), Amazon Linux 2023 (Arm) |
| Disk | 30 GiB gp3 |
| Cost | about US$22/month in Sydney (on-demand, before credits): instance ~$15.3, public IPv4 ~$3.7, disk ~$2.9 |
| Time | about 15 minutes of clicking, then ~10 minutes for the first build |

Before you start: the GitHub repo must be **public** with the code pushed, because the server clones it.
Use **Asia Pacific (Sydney)** for every regional step (the region menu appears once you open EC2; IAM is global).

## 1. A role that lets Session Manager reach the server

IAM → **Roles** → **Create role**
1. Trusted entity: **AWS service**, use case **EC2** → Next.
2. Permissions: search and tick **AmazonSSMManagedInstanceCore** → Next.
3. Role name: `folio-ec2-ssm` → **Create role**.

## 2. Launch the server

EC2 → **Instances** → **Launch instances**
1. Name: `folio`.
2. Application and OS image: **Amazon Linux 2023 AMI**, architecture **64-bit (Arm)**.
3. Instance type: **t4g.small**.
4. Key pair: **Proceed without a key pair** (Session Manager replaces SSH).
5. Network settings → **Edit**:
   - Auto-assign public IP: **Enable**.
   - Firewall: **Create security group**, name `folio-web`.
   - **Remove** the SSH (port 22) rule.
   - **Add security group rule**: type **HTTP**, source **Anywhere** (`0.0.0.0/0`).
   - **Add security group rule**: type **HTTPS**, source **Anywhere** (`0.0.0.0/0`).
   - Check both rules are listed: the console may start with none at all.
6. Configure storage: **30** GiB, **gp3**.
7. Advanced details:
   - IAM instance profile: **folio-ec2-ssm**.
   - Metadata version: **V2 only** (the default).
   - User data: paste the whole of [`user-data.sh`](user-data.sh).
8. **Launch instance**.

## 3. Wait for the first build

The first boot installs Docker and builds both images: about 10 minutes. To watch it:
EC2 → Instances → `folio` → **Connect** → **Session Manager** → **Connect**, then

```bash
sudo tail -f /var/log/folio-setup.log      # ends with "Folio is up on port 80"
```

Session Manager can take a few minutes after launch before it offers **Connect**.

If the log stops with an error instead (for example a download that failed), run the setup again. It
is safe to repeat: it keeps the code and the database password it already created.

```bash
sudo bash /var/lib/cloud/instance/scripts/part-001
```

## 4. A fixed address (only after "Folio is up")

Do this step **after** the build has finished: attaching an Elastic IP changes the server's public
address, which can cut off the downloads the setup is still doing.

EC2 → **Elastic IPs** → **Allocate Elastic IP address** → Allocate. Select it → **Actions** →
**Associate Elastic IP address** → instance `folio` → Associate.

The app is now at `http://<that Elastic IP>/` (HTTPS comes in step 5), and the address stays the same across restarts.
Open it: create a note, edit it, delete it.

If something looks wrong (in the Session Manager tab):

```bash
cd /opt/folio
sudo docker compose ps                     # four services, db "healthy"
sudo docker compose logs backend --tail 50 # Spring Boot errors, if any
```

## 5. Turn on HTTPS

Tell Caddy the server's address (your Elastic IP), and it fetches a Let's Encrypt certificate for it:

```bash
cd /opt/folio
echo "SITE_ADDRESS=<your Elastic IP>" | sudo tee -a .env
sudo docker compose up -d
sudo docker compose logs caddy --tail 30   # look for "certificate obtained successfully"
```

The app is now at `https://<your Elastic IP>/`, and `http://` redirects there. Certificates for an IP
address last about 6 days; Caddy renews them on its own. Keep ports 80 and 443 open: Let's Encrypt
checks them when it renews.

## 6. Updating after a new push

```bash
cd /opt/folio && sudo git pull && sudo docker compose up -d --build
```

If `caddy/Caddyfile` changed, also run `sudo docker compose restart caddy` (Caddy reads it only at start).
The database and the certificates are in Docker volumes, so they survive updates and reboots.

## 7. Stopping the bill

Terminate the instance (EC2 → Instances → `folio` → Instance state → **Terminate**), then **release**
the Elastic IP (an Elastic IP that isn't attached to a running instance is still billed). Setting a
small AWS Budget alert is a good idea while the app is running.
