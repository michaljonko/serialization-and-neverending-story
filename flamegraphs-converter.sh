#!/bin/bash

find build/reports/jmh/profiler -type d -name "*Throughput*" | while read -r dir; do
    file="$dir/jfr-cpu.jfr"
    echo $file
    if [[ -f "$file" ]]; then
	$ASYNC_PROFILER_DIR/bin/jfrconv -o html --cpu "$file" "$file.html"
	$ASYNC_PROFILER_DIR/bin/jfrconv -o html --alloc "$file" "$file-alloc.html"
    fi
done
