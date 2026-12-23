#!/usr/bin/env bash

# Usage :
# ./run_pipeline.sh [all|2dho|young|quantum_tunneling|start_db|reset_db|<make_target>] [nb_it]
# ./run_pipeline.sh all 30
# SCHEME=BTCS MAX_ITER=50 EPSILON=1e-10 ./run_pipeline.sh young 30
# SCHEME=CTCS ./run_pipeline.sh 2dho 40

set -e

if [ -x ".venv/bin/python" ]; then
  PYTHON_BIN=".venv/bin/python"
else
  PYTHON_BIN="python3"
fi

TARGET="${1:-all-timed}"
NB_IT="${2:-30}"
SCHEME="${SCHEME:-FTCS}"
MAX_ITER="${MAX_ITER:-50}"
EPSILON="${EPSILON:-1e-10}"

print_make_targets() {
  grep -E '^[A-Za-z0-9_.-]+:' Makefile \
    | cut -d: -f1 \
    | sort -u
}

is_make_target() {
  local target="$1"
  grep -qE "^${target}:" Makefile
}

usage() {
  echo "Usage: ./run_pipeline.sh [all|all_time|vtk_now|2dho|young|quantum_tunneling|start_db|reset_db|targets|<make_target>] [nb_it]"
  echo ""
  echo "DB helpers:"
  echo "  start_db   Start MongoDB and ensure app user exists"
  echo "  reset_db   Drop and recreate MongoDB db + app user"
  echo "  targets    Show all Makefile targets"
  echo ""
  echo "Makefile passthrough:"
  echo "  Any target from Makefile can be called directly"
  echo "  Example: ./run_pipeline.sh refresh_bindings"
  echo ""
  echo "Makefile targets:"
  print_make_targets
  echo ""
  echo "Variables optionnelles:"
  echo "  SCHEME   (default: FTCS)"
  echo "  MAX_ITER (default: 50)"
  echo "  EPSILON  (default: 1e-10)"
}

case "${TARGET}" in
  all_time|all-timed)
    time_summary=""
    for scheme in FTCS BTCS CTCS;
    do
      for experiment in quantum_tunneling young 2dho;
      do
        run_tag="${experiment}-${scheme}"
        SECONDS=0
        "$PYTHON_BIN" src/00-generate_example-bis.py "$experiment" "$scheme" "$run_tag" --nb-it "$NB_IT"
        "$PYTHON_BIN" src/01-preprocessor-bis.py "${run_tag}.json"
        "$PYTHON_BIN" src/02-solver-bis.py "$run_tag"
        "$PYTHON_BIN" src/03-postprocessor-bis.py "$run_tag"
        time_summary+="${experiment}-${scheme}: ${SECONDS}s"$'\n'
      done
    done
    echo ""
    printf '%b' "$time_summary"
    ;;
  vtk_now|vtk-now|vtk)
    echo "Regenerating VTK files from BIS pipeline outputs..."
    for scheme in FTCS BTCS CTCS; do
      for experiment in quantum_tunneling young 2dho; do
        run_tag="${experiment}-${scheme}"
        "$PYTHON_BIN" src/03-postprocessor-bis.py "$run_tag" || true
      done
    done
    echo "VTK regeneration complete"
    ;;
  2dho)
    run_tag="2dho-${SCHEME}"
    "$PYTHON_BIN" src/00-generate_example-bis.py 2dho "$SCHEME" "$run_tag" --nb-it "$NB_IT"
    "$PYTHON_BIN" src/01-preprocessor-bis.py "${run_tag}.json"
    "$PYTHON_BIN" src/02-solver-bis.py "$run_tag"
    "$PYTHON_BIN" src/03-postprocessor-bis.py "$run_tag"
    ;;
  young)
    run_tag="young-${SCHEME}"
    "$PYTHON_BIN" src/00-generate_example-bis.py young "$SCHEME" "$run_tag" --nb-it "$NB_IT"
    "$PYTHON_BIN" src/01-preprocessor-bis.py "${run_tag}.json"
    "$PYTHON_BIN" src/02-solver-bis.py "$run_tag"
    "$PYTHON_BIN" src/03-postprocessor-bis.py "$run_tag"
    ;;
  quantum_tunneling)
    run_tag="quantum_tunneling-${SCHEME}"
    "$PYTHON_BIN" src/00-generate_example-bis.py quantum_tunneling "$SCHEME" "$run_tag" --nb-it "$NB_IT"
    "$PYTHON_BIN" src/01-preprocessor-bis.py "${run_tag}.json"
    "$PYTHON_BIN" src/02-solver-bis.py "$run_tag"
    "$PYTHON_BIN" src/03-postprocessor-bis.py "$run_tag"
    ;;
  all)
    for scheme in FTCS BTCS CTCS; do
      for experiment in quantum_tunneling young 2dho; do
      "$PYTHON_BIN" src/00-generate_example-bis.py ${experiment} ${scheme} "${experiment}-${scheme}" --nb-it "$NB_IT" # experiment algo output_base_name
      "$PYTHON_BIN" src/01-preprocessor-bis.py "${experiment}-${scheme}.json" # 
      "$PYTHON_BIN" src/02-solver-bis.py "${experiment}-${scheme}" # experiment tag
      "$PYTHON_BIN" src/03-postprocessor-bis.py "${experiment}-${scheme}"
      done
    done
    ;;
  start_db|start-db)
    bash src/mongo_start_db.sh
    ;;
  reset_db|reset-db)
    bash src/mongo_reset_db.sh
    ;;
  targets)
    print_make_targets
    ;;
  -h|--help|help)
    usage
    ;;
  *)
    if is_make_target "$TARGET"; then
      make "$TARGET"
    else
      echo "Unknown target: ${TARGET}" >&2
      usage
      exit 1
    fi
    ;;
esac
