package com.example.data

import com.example.model.Direction.*
import com.example.model.GridCell
import com.example.model.GridPoint

internal object SolutionsGenetic {

    val byLevelId: Map<String, Map<GridPoint, GridCell>> = mapOf(
        "lvl_07_contains_ca" to sol {
            b(0, 1, SOUTH); vca(1, 1, NORTH, true); b(2, 1, SOUTH); b(3, 1, SOUTH); b(4, 1, WEST)
            b(0, 2, EAST); b(1, 2, NORTH); br(2, 2); b(3, 2, WEST); b(4, 2, EAST); b(5, 2, EAST); b(6, 2, SOUTH)
            b(2, 3, EAST); b(3, 3, EAST); vca(4, 3, EAST, false); b(6, 3, SOUTH)
            b(3, 4, NORTH); b(4, 4, SOUTH); b(6, 4, SOUTH)
            b(3, 5, NORTH); br(4, 5); b(5, 5, WEST); b(6, 5, WEST)
            b(4, 6, SOUTH)
            b(4, 7, SOUTH)
        },

        "lvl_08_even_a" to sol {
            b(4, 1, SOUTH)
            b(4, 2, SOUTH)
            b(2, 3, SOUTH); b(3, 3, WEST); br(4, 3); b(5, 3, WEST)
            b(2, 4, SOUTH); b(3, 4, SOUTH); b(4, 4, WEST); b(5, 4, NORTH); b(6, 4, WEST); b(7, 4, WEST)
            b(2, 5, EAST); br(3, 5); b(4, 5, EAST); vca(5, 5, EAST, false); b(7, 5, NORTH)
            b(3, 6, EAST); b(4, 6, SOUTH); b(5, 6, WEST); b(7, 6, NORTH)
            b(3, 7, NORTH); vca(4, 7, SOUTH, true); b(5, 7, EAST); b(6, 7, EAST); b(7, 7, NORTH)
        },

        "lvl_12_c_then_a" to sol {
            b(5, 0, SOUTH); b(6, 0, WEST)
            b(4, 1, EAST); b(5, 1, EAST); vca(6, 1, EAST, true)
            b(6, 2, SOUTH)
            b(6, 3, SOUTH)
            b(4, 4, SOUTH); b(5, 4, WEST); b(6, 4, WEST)
            b(4, 5, EAST); vca(5, 5, EAST, false)
            b(5, 6, SOUTH)
            b(5, 7, SOUTH)
            b(5, 8, WEST)
        },

        "lvl_15_binary_4" to sol {
            b(2, 1, SOUTH); b(3, 1, WEST); b(4, 1, WEST); b(6, 1, EAST); b(7, 1, EAST); b(8, 1, SOUTH)
            b(1, 2, SOUTH); br(2, 2); b(3, 2, WEST); b(4, 2, WEST); vca(5, 2, NORTH, false); vca(6, 2, EAST, false); b(8, 2, SOUTH)
            b(1, 3, SOUTH); b(2, 3, EAST); vca(3, 3, EAST, false); b(5, 3, NORTH); b(6, 3, EAST); b(7, 3, SOUTH); b(8, 3, SOUTH)
            b(1, 4, EAST); b(2, 4, EAST); br(3, 4); b(4, 4, EAST); b(5, 4, NORTH); b(6, 4, WEST); br(7, 4); b(8, 4, WEST)
            b(2, 5, NORTH); vca(3, 5, SOUTH, true); b(4, 5, SOUTH); b(5, 5, SOUTH); vca(6, 5, WEST, true); b(7, 5, WEST); b(8, 5, WEST)
            b(3, 6, SOUTH); b(4, 6, EAST); br(5, 6); b(6, 6, SOUTH); b(8, 6, NORTH)
            b(3, 7, SOUTH); b(5, 7, SOUTH); b(6, 7, EAST); b(7, 7, EAST); b(8, 7, NORTH)
            b(3, 8, EAST); b(5, 8, WEST)
        },

        "lvl_17_both_ca" to sol {
            b(0, 0, SOUTH); b(1, 0, WEST); b(2, 0, WEST)
            b(0, 1, SOUTH); b(1, 1, EAST); vca(2, 1, EAST, true); b(4, 1, SOUTH)
            b(0, 2, SOUTH); b(1, 2, NORTH); b(2, 2, SOUTH); b(4, 2, SOUTH)
            b(0, 3, SOUTH); b(1, 3, NORTH); br(2, 3); b(3, 3, WEST); b(4, 3, WEST)
            b(0, 4, SOUTH); b(1, 4, SOUTH); b(2, 4, WEST)
            b(0, 5, SOUTH); b(1, 5, EAST); vca(2, 5, EAST, false)
            b(0, 6, SOUTH); b(2, 6, SOUTH)
            b(0, 7, SOUTH); vca(1, 7, NORTH, true); b(2, 7, EAST); b(3, 7, EAST); b(4, 7, SOUTH)
            b(0, 8, EAST); b(1, 8, NORTH)
        },

        "lvl_18_wrap_c" to sol {
            b(4, 1, EAST); vca(5, 1, EAST, true)
            b(3, 2, SOUTH); b(4, 2, WEST); b(5, 2, EAST); b(6, 2, SOUTH)
            b(3, 3, EAST); vca(4, 3, EAST, true); b(6, 3, SOUTH)
            b(2, 4, SOUTH); br(3, 4); b(4, 4, WEST); b(5, 4, WEST); b(6, 4, WEST)
            b(2, 5, SOUTH); b(3, 5, NORTH); b(4, 5, WEST)
            b(2, 6, EAST); b(3, 6, EAST); vca(4, 6, EAST, true); b(5, 6, EAST); b(6, 6, SOUTH)
            b(3, 7, NORTH); b(4, 7, WEST); b(6, 7, SOUTH)
            b(5, 8, WEST); b(6, 8, WEST)
        },

        "lvl_19_even_len" to sol {
            b(3, 1, SOUTH); b(4, 1, WEST); b(5, 1, WEST)
            b(3, 2, SOUTH); b(5, 2, NORTH)
            b(3, 3, SOUTH); vca(4, 3, NORTH, false); b(5, 3, NORTH)
            b(2, 4, SOUTH); vca(3, 4, SOUTH, false); b(4, 4, NORTH)
            b(2, 5, EAST); br(3, 5); b(4, 5, NORTH)
            b(3, 6, SOUTH)
            b(3, 7, SOUTH)
            b(3, 8, EAST)
        },

        "lvl_20_four_base_gt" to sol {
            b(4, 1, EAST); b(5, 1, EAST); b(6, 1, SOUTH)
            b(0, 2, EAST); b(1, 2, SOUTH); b(2, 2, WEST); b(4, 2, EAST); br(5, 2); br(6, 2); b(7, 2, SOUTH)
            b(0, 3, NORTH); vca(1, 3, SOUTH, false); b(2, 3, NORTH); b(4, 3, NORTH); vca(5, 3, WEST, false); b(6, 3, WEST); b(7, 3, SOUTH)
            vgt(1, 4, SOUTH, false); b(2, 4, NORTH); vgt(3, 4, NORTH, false); b(5, 4, EAST); b(6, 4, NORTH); b(7, 4, SOUTH)
            b(1, 5, SOUTH); b(3, 5, NORTH); b(4, 5, WEST); b(5, 5, WEST); b(6, 5, WEST); b(7, 5, WEST)
            b(1, 6, SOUTH)
            b(1, 7, SOUTH)
            b(1, 8, EAST); b(2, 8, EAST); b(3, 8, EAST)
        },

        "lvl_21_flip_first" to sol {
            b(1, 1, SOUTH); b(2, 1, WEST); b(3, 1, WEST); br(4, 1); b(5, 1, WEST); b(6, 1, WEST)
            b(1, 2, SOUTH); wa(2, 2, SOUTH); b(3, 2, WEST); b(4, 2, EAST); wg(5, 2, SOUTH); b(6, 2, NORTH)
            b(1, 3, SOUTH); b(2, 3, EAST); br(3, 3); b(4, 3, SOUTH); b(5, 3, EAST); br(6, 3); b(7, 3, EAST); b(8, 3, SOUTH)
            b(0, 4, SOUTH); b(1, 4, WEST); b(2, 4, WEST); vca(3, 4, WEST, false); b(4, 4, WEST); wa(5, 4, WEST); br(6, 4); b(7, 4, WEST); b(8, 4, SOUTH)
            b(0, 5, SOUTH); b(3, 5, SOUTH); b(4, 5, NORTH); b(5, 5, WEST); b(6, 5, NORTH); b(7, 5, NORTH); b(8, 5, SOUTH)
            b(0, 6, SOUTH); b(3, 6, EAST); wc(4, 6, NORTH); b(5, 6, NORTH); b(6, 6, NORTH); vca(7, 6, WEST, true); b(8, 6, WEST)
            b(0, 7, SOUTH); vgt(2, 7, NORTH, true); b(3, 7, SOUTH); wc(5, 7, NORTH); b(6, 7, WEST); b(7, 7, WEST)
            b(0, 8, EAST); b(1, 8, EAST); b(2, 8, NORTH); b(3, 8, EAST)
        },

        "lvl_22_no_triple" to sol {
            b(5, 1, SOUTH)
            b(5, 2, EAST); b(6, 2, SOUTH)
            b(4, 3, EAST); b(5, 3, EAST); br(6, 3); b(7, 3, SOUTH)
            b(4, 4, NORTH); b(5, 4, SOUTH); vca(6, 4, SOUTH, true); b(7, 4, SOUTH)
            b(1, 5, SOUTH); b(2, 5, WEST); b(3, 5, WEST); br(4, 5); br(5, 5); b(6, 5, WEST); b(7, 5, SOUTH)
            b(1, 6, SOUTH); b(4, 6, NORTH); b(5, 6, SOUTH); b(6, 6, WEST); br(7, 6); b(8, 6, WEST); b(9, 6, WEST)
            b(1, 7, SOUTH); b(3, 7, SOUTH); br(4, 7); vca(5, 7, SOUTH, true); br(6, 7); b(7, 7, SOUTH); b(8, 7, EAST); br(9, 7); b(10, 7, SOUTH)
            b(1, 8, SOUTH); b(3, 8, SOUTH); b(4, 8, NORTH); b(5, 8, SOUTH); b(6, 8, NORTH); vca(7, 8, SOUTH, true); b(8, 8, NORTH); b(9, 8, NORTH); b(10, 8, SOUTH)
            b(1, 9, SOUTH); vca(3, 9, SOUTH, true); b(4, 9, NORTH); b(5, 9, SOUTH); b(7, 9, SOUTH); b(8, 9, WEST); vca(9, 9, WEST, true); b(10, 9, WEST)
            b(1, 10, EAST); b(2, 10, EAST); b(3, 10, EAST); b(4, 10, EAST); b(6, 10, WEST); b(7, 10, WEST)
        },

        // lvl_23_complement (13x13, 82 parts)
        "lvl_23_complement" to sol {
            b(6, 1, SOUTH)
            b(4, 2, EAST); b(5, 2, EAST); br(6, 2); b(7, 2, EAST); b(8, 2, EAST); b(9, 2, SOUTH)
            b(4, 3, NORTH); wt(5, 3, WEST); b(6, 3, EAST); wx(7, 3, SOUTH); b(9, 3, EAST); b(10, 3, EAST); b(11, 3, EAST); b(12, 3, SOUTH)
            b(4, 4, EAST); b(5, 4, NORTH); b(6, 4, EAST); b(7, 4, EAST); b(8, 4, EAST); b(9, 4, EAST); br(10, 4); b(11, 4, EAST); b(12, 4, SOUTH)
            b(2, 5, EAST); b(3, 5, EAST); br(4, 5); wg(5, 5, EAST); b(6, 5, NORTH); b(8, 5, NORTH); wc(9, 5, EAST); b(10, 5, NORTH); b(12, 5, SOUTH)
            b(2, 6, NORTH); b(3, 6, EAST); br(4, 6); b(5, 6, EAST); b(6, 6, SOUTH); b(7, 6, EAST); b(8, 6, NORTH); b(9, 6, NORTH); b(12, 6, SOUTH)
            b(2, 7, NORTH); vca(3, 7, NORTH, false); b(4, 7, NORTH); b(6, 7, SOUTH); wa(7, 7, NORTH); b(8, 7, EAST); vgt(9, 7, EAST, false); b(10, 7, SOUTH); b(12, 7, SOUTH)
            b(3, 8, NORTH); b(6, 8, EAST); br(7, 8); b(8, 8, NORTH); b(9, 8, SOUTH); b(10, 8, SOUTH); b(12, 8, SOUTH)
            b(3, 9, NORTH); vxu(5, 9, NORTH, true); b(6, 9, SOUTH); b(7, 9, NORTH); b(8, 9, WEST); b(9, 9, WEST); b(10, 9, SOUTH); b(12, 9, SOUTH)
            b(3, 10, NORTH); b(4, 10, WEST); br(5, 10); br(6, 10); b(7, 10, WEST); b(8, 10, WEST); b(9, 10, WEST); br(10, 10); b(11, 10, WEST); b(12, 10, WEST)
            b(5, 11, NORTH); br(6, 11); b(7, 11, WEST); b(8, 11, WEST); b(9, 11, WEST); b(10, 11, WEST)
        }
    )
}
