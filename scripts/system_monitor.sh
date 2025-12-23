#!/bin/bash
echo "===== System Monitoring Script ====="
echo "Date: $(date)"
echo "-----------------------------------"
echo "System Uptime:"
uptime
echo "-----------------------------------"
echo "Memory Usage:"
free -m
echo "-----------------------------------"
echo "Disk Usage:"
df -h
echo "-----------------------------------"
echo "Script Executed Successfully"
