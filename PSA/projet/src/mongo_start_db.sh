#!/usr/bin/env bash

# Start MongoDB service at boot and now.
sudo systemctl enable mongod
sudo systemctl start mongod

# Print current service status for quick check.
sudo systemctl status mongod

echo "MongoDB started"