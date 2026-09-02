Postgres data layout change (Postgres 18+)

Problem

Postgres 18+ stores data under a major-version-specific subdirectory (e.g. /var/lib/postgresql/18/docker). Older deployments often used /var/lib/postgresql/data directly. When upgrading the image without migrating the data, the container can see an "unused mount/volume" at /var/lib/postgresql/data and refuse to reuse it.

Safe migration overview (recommended)

1) Create a logical dump of your databases (safe, portable). Use the included script or run:

   docker-compose exec postgres pg_dumpall -U ${POSTGRES_USER:-admin} > db-backups/backup-$(date +%F_%H%M).sql

   If the container is not running:

   docker-compose run --rm postgres sh -c "pg_dumpall -U ${POSTGRES_USER:-admin}" > db-backups/backup.sql

2) Bring the compose stack down:

   docker-compose down

3) Create a fresh volume so Postgres can initialize the new layout, or remove the old volume (manual careful step):

   # List volumes to find the exact name (project prefix may apply)
   docker volume ls

   # Option A: remove the existing postgres volume (destructive)
   docker volume rm <volume-name>

   # Option B: create a fresh volume and map it by adjusting compose or using the same name
   docker volume create postgres_data

4) Start the stack to let Postgres initialize the new layout:

   docker-compose up -d postgres

   Wait for initialization logs then stop the container (if needed) so you can restore.

5) Restore the logical dump:

   docker-compose exec -T postgres psql -U ${POSTGRES_USER:-admin} -f - < db-backups/backup-YYYY_MM_DD_HHMM.sql

   Or if container not running:

   docker-compose run --rm -T postgres sh -c "psql -U ${POSTGRES_USER:-admin}" < db-backups/backup.sql

6) Verify application connects and data is intact.

Notes & safety

- Logical dumps (pg_dumpall / pg_dump) are the safest way to migrate between major versions.
- Do NOT delete volumes unless you have a verified backup.
- If you need to preserve WAL/physical files and perform pg_upgrade, consult Postgres docs and the docker-library/postgres migration guides: https://github.com/docker-library/postgres/pull/1259 and https://github.com/docker-library/postgres/issues/37

Troubleshooting

- If postgres fails to start, check container logs: docker-compose logs postgres
- If authentication prevents dumps, ensure POSTGRES_USER/POSTGRES_PASSWORD environment variables are set or run as a superuser.

Contact

Add a note in repo README linking to this document so contributors know how to migrate safely.
