run_and_compare() {
    INPUT_FILE="$1"
    OUTPUT_FILE="$2"

    echo "Now running $INPUT_FILE --> $OUTPUT_FILE"

    ./run.sh "$INPUT_FILE" .temp_file
    if java test/util/Comparer.java .temp_file "$OUTPUT_FILE"; then
        echo "$INPUT_FILE --> $OUTPUT_FILE failed";
    fi

    rm .temp_file
}

run_and_compare "test/input/test_1.txt" "test/output/test_1.toml"
run_and_compare "test/input/test_2.txt" "test/output/test_2.toml"
run_and_compare "test/input/test_3.txt" "test/output/test_3.toml"
run_and_compare "test/input/test_4.txt" "test/output/test_4.toml"
run_and_compare "test/input/test_5.txt" "test/output/test_5.toml"
run_and_compare "test/input/test_6.txt" "test/output/test_6.toml"
run_and_compare "test/input/test_7.txt" "test/output/test_7.toml"
run_and_compare "test/input/test_8.txt" "test/output/test_8.toml"
run_and_compare "test/input/test_9.txt" "test/output/test_9.toml"
run_and_compare "test/input/test_10.txt" "test/output/test_10.toml"

