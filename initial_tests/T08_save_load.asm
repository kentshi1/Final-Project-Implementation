.text
main:
    item $t0, 123
    save $t0, 0($gp)
    load $t1, 0($gp)
    check $t1
    halt
