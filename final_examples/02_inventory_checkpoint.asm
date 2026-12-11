.data
title: .asciiz "Inventory checkpoint.\n"
done:  .asciiz "Checkpoint complete.\n"

.text
main:
    text title

    # Input: 6 * 7 and item ID 1 (Butterscotch Pie).
    item $t0, 6
    item $t1, 7
    lv $t2, $t0, $t1
    save $t2, 0($gp)
    load $t3, 0($gp)
    check $t3

    item $t4, 1
    use $t4

    item $t5, 4
    item $t6, 2
    exp $t7, $t5, $t6
    check $t7

    text done
    halt
