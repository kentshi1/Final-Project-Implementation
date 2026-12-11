.text
main:
    item $t0, 1
    talk $t0, nonzero_case
    item $t1, 0
    check $t1
    halt

nonzero_case:
    item $t1, 2
    check $t1
    halt
