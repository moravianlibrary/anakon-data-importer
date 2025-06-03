#!/bin/bash

# ==== Configuration ====
ES_HOST="FIXME"
ES_ADMIN_USER="FIXME"
ES_ADMIN_PASSWORD="FIXME"

NEW_USER="FIXME"
NEW_PASS="FIXME"
ROLE_NAME="anakon_read_write_role"

# ==== 1. Create role ====
curl -X PUT "$ES_HOST/_security/role/$ROLE_NAME" \
  -u "$ES_ADMIN_USER:$ES_ADMIN_PASSWORD" \
  -H 'Content-Type: application/json' \
  -d '{
    "indices": [
      {
        "names": [ "anakon_*" ],
        "privileges": [ "read", "view_index_metadata", "write", "delete"]
      }
    ]
  }'

echo -e "\n✅ Role created: $ROLE_NAME"

# ==== 2. Create user and assign role ====
curl -X POST "$ES_HOST/_security/user/$NEW_USER" \
  -u "$ES_ADMIN_USER:$ES_ADMIN_PASSWORD" \
  -H 'Content-Type: application/json' \
  -d "{
    \"password\": \"$NEW_PASS\",
    \"roles\": [\"$ROLE_NAME\"],
    \"full_name\": \"Anakon Read-Write\",
    \"email\": \"anakon.readwrite@trinera.cz\"
  }"

echo -e "\n✅ User created: $NEW_USER (with role $ROLE_NAME)"
