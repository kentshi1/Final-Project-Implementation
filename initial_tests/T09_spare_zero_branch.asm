.text
main:
    item $t0, 0
    spare $t0, zero_case
    item $t1, 99
    check $t1
    halt

zero_case:
    item $t1, 1
    check $t1
    halt
