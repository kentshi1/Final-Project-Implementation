.data
title:   .asciiz "Ruins battle begins.\n"
victory: .asciiz "The monster is spared.\n"

.text
main:
    text title

    # Input: starting HP = 3, damage per turn = 1.
    item $t0, 3
    item $t1, 1

loop:
    check $t0
    hurt $t0, $t0, $t1
    talk $t0, loop

    text victory
    halt
