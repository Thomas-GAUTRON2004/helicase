package com.example.data

import com.example.model.Direction.*
import com.example.model.GridCell
import com.example.model.GridPoint

internal object SolutionsClassicEasy {

    val byLevelId: Map<String, Map<GridPoint, GridCell>> = mapOf(
        "cl_01_robotoast" to sol {
            b(3, 1, SOUTH)
            b(3, 2, SOUTH)
            b(3, 3, SOUTH)
            b(3, 4, SOUTH)
            b(3, 5, SOUTH)
        },

        "cl_02_robocoffee" to sol {
            vca(3, 1, EAST, true)
            b(3, 2, SOUTH)
            b(3, 3, SOUTH)
            b(3, 4, SOUTH)
            b(3, 5, SOUTH)
        },

        "cl_03_robolamp" to sol {
            b(3, 1, SOUTH); vca(4, 1, NORTH, false); b(5, 1, SOUTH)
            b(3, 2, SOUTH); b(4, 2, NORTH); b(5, 2, WEST)
            b(3, 3, SOUTH)
            b(3, 4, EAST); b(4, 4, EAST); b(5, 4, EAST); b(6, 4, SOUTH)
            b(1, 5, SOUTH); b(2, 5, WEST); b(3, 5, WEST); b(4, 5, WEST); b(6, 5, SOUTH)
            b(1, 6, SOUTH); b(4, 6, NORTH); b(6, 6, SOUTH)
            b(1, 7, SOUTH); vca(2, 7, NORTH, true); b(3, 7, SOUTH); b(4, 7, NORTH); vca(5, 7, NORTH, false); b(6, 7, SOUTH)
            b(1, 8, EAST); b(2, 8, NORTH); b(3, 8, EAST); b(5, 8, NORTH); b(6, 8, WEST)
        },

        "cl_04_robofish" to sol {
            b(3, 1, SOUTH); b(4, 1, WEST)
            vca(3, 2, SOUTH, false); b(4, 2, NORTH)
            b(3, 3, SOUTH)
            b(3, 4, SOUTH)
            b(3, 5, SOUTH)
        },

        "cl_05_robobugs" to sol {
            b(3, 1, SOUTH); b(4, 1, WEST)
            b(1, 2, SOUTH); b(2, 2, WEST); br(3, 2); b(4, 2, WEST); b(5, 2, WEST); b(6, 2, WEST); b(7, 2, WEST)
            b(1, 3, SOUTH); b(2, 3, SOUTH); vca(3, 3, SOUTH, false); b(4, 3, NORTH); b(7, 3, NORTH)
            b(0, 4, SOUTH); br(1, 4); br(2, 4); b(3, 4, WEST); b(7, 4, NORTH)
            b(0, 5, SOUTH); b(1, 5, EAST); br(2, 5); b(3, 5, EAST); vca(4, 5, EAST, false); b(5, 5, EAST); b(6, 5, SOUTH); b(7, 5, NORTH)
            b(0, 6, SOUTH); b(2, 6, EAST); b(3, 6, EAST); b(4, 6, SOUTH); b(6, 6, SOUTH); b(7, 6, NORTH)
            b(0, 7, SOUTH); vca(4, 7, SOUTH, false); b(5, 7, EAST); br(6, 7); b(7, 7, NORTH)
            b(0, 8, EAST); b(1, 8, EAST); b(2, 8, EAST); b(3, 8, EAST); b(5, 8, WEST); b(6, 8, WEST)
        },

        "cl_06_robocats" to sol {
            b(4, 1, SOUTH); b(5, 1, WEST); b(6, 1, WEST)
            b(4, 2, SOUTH); b(6, 2, NORTH)
            b(4, 3, SOUTH); vca(5, 3, NORTH, true); vca(6, 3, EAST, true)
            b(4, 4, EAST); b(5, 4, NORTH); b(6, 4, EAST); b(7, 4, SOUTH); b(8, 4, WEST)
            b(5, 5, NORTH); b(6, 5, WEST); vca(7, 5, SOUTH, false); b(8, 5, NORTH)
            b(7, 6, SOUTH)
            b(7, 7, SOUTH)
            b(5, 8, WEST); b(6, 8, WEST); b(7, 8, WEST)
        },

        "cl_07_robobears" to sol {
            b(2, 1, EAST); b(3, 1, SOUTH); b(4, 1, EAST); b(5, 1, SOUTH)
            b(0, 2, SOUTH); b(1, 2, WEST); br(2, 2); vca(3, 2, SOUTH, true); b(4, 2, SOUTH); vca(5, 2, SOUTH, false); b(6, 2, SOUTH)
            b(0, 3, SOUTH); b(2, 3, NORTH); br(3, 3); b(4, 3, WEST); b(5, 3, SOUTH); b(6, 3, SOUTH)
            b(0, 4, SOUTH); vca(1, 4, NORTH, false); b(2, 4, NORTH); b(3, 4, SOUTH); b(4, 4, WEST); b(5, 4, WEST); b(6, 4, SOUTH)
            b(0, 5, EAST); b(1, 5, NORTH); b(3, 5, SOUTH); b(5, 5, EAST); b(6, 5, SOUTH); vca(7, 5, NORTH, false); b(8, 5, SOUTH)
            b(3, 6, SOUTH); b(5, 6, NORTH); vca(6, 6, SOUTH, true); b(7, 6, NORTH); b(8, 6, WEST)
            b(3, 7, SOUTH); b(4, 7, WEST); b(5, 7, WEST); b(6, 7, WEST)
            b(3, 8, EAST)
        },

        "cl_08_rccars" to sol {
            b(4, 1, SOUTH)
            b(4, 2, SOUTH)
            b(4, 3, SOUTH)
            b(1, 4, SOUTH); b(2, 4, WEST); b(3, 4, WEST); b(4, 4, WEST)
            b(0, 5, EAST); br(1, 5); b(2, 5, EAST); b(3, 5, EAST); b(4, 5, SOUTH)
            b(0, 6, NORTH); b(1, 6, SOUTH); b(2, 6, EAST); wa(3, 6, SOUTH); b(4, 6, SOUTH)
            b(0, 7, NORTH); b(1, 7, EAST); vca(2, 7, EAST, true); b(3, 7, SOUTH); wc(4, 7, SOUTH)
            b(0, 8, NORTH); b(1, 8, WEST); b(2, 8, WEST); b(3, 8, EAST)
        },

        "cl_09_robocars" to sol {
            wt(1, 1, EAST); b(2, 1, SOUTH); wg(3, 1, SOUTH); b(4, 1, WEST)
            b(1, 2, NORTH); b(2, 2, EAST); b(3, 2, SOUTH); b(4, 2, WEST)
            b(1, 3, NORTH); b(2, 3, WEST); vca(3, 3, SOUTH, false); br(4, 3); b(5, 3, SOUTH)
            b(3, 4, SOUTH); b(4, 4, NORTH); b(5, 4, SOUTH)
            b(3, 5, SOUTH); wg(4, 5, NORTH); b(5, 5, WEST)
            b(3, 6, SOUTH)
            b(3, 7, EAST); vgt(4, 7, EAST, true)
        },

        "cl_10_robostilts" to sol {
            b(5, 1, SOUTH)
            b(0, 2, EAST); wc(1, 2, SOUTH); b(2, 2, SOUTH); b(3, 2, WEST); b(4, 2, WEST); b(5, 2, WEST)
            b(0, 3, NORTH); b(1, 3, SOUTH); wg(2, 3, SOUTH)
            b(0, 4, NORTH); b(1, 4, EAST); b(2, 4, SOUTH); b(3, 4, WEST); b(4, 4, WEST)
            b(0, 5, NORTH); b(1, 5, WEST); vca(2, 5, SOUTH, true); b(3, 5, SOUTH); b(4, 5, NORTH); wa(5, 5, WEST)
            b(2, 6, SOUTH); b(3, 6, EAST); b(4, 6, EAST); b(5, 6, NORTH)
            b(2, 7, EAST); b(3, 7, EAST); b(4, 7, EAST); wt(5, 7, SOUTH)
            b(5, 8, SOUTH)
            b(5, 9, SOUTH)
        },

        "cl_11_milidogs" to sol {
            b(2, 1, SOUTH); b(3, 1, WEST); b(4, 1, WEST)
            b(2, 2, SOUTH); b(3, 2, EAST); b(4, 2, SOUTH); vca(5, 2, NORTH, false); b(6, 2, SOUTH)
            b(2, 3, SOUTH); b(3, 3, NORTH); vca(4, 3, SOUTH, true); b(5, 3, NORTH); b(6, 3, WEST)
            b(2, 4, SOUTH); b(4, 4, SOUTH); b(5, 4, NORTH)
            b(2, 5, EAST); b(3, 5, EAST); br(4, 5); b(5, 5, NORTH)
            b(4, 6, SOUTH)
            b(4, 7, SOUTH)
        },

        "cl_12_soldiers" to sol {
            wa(3, 1, SOUTH); b(4, 1, WEST)
            b(3, 2, SOUTH)
            b(2, 3, SOUTH); b(3, 3, WEST)
            wa(2, 4, EAST); b(3, 4, EAST); b(4, 4, SOUTH)
            b(4, 5, SOUTH)
            wa(4, 6, SOUTH)
            b(4, 7, SOUTH)
        },

        "cl_15_robotanks" to sol {
            b(1, 1, SOUTH); b(2, 1, WEST); b(3, 1, WEST); b(4, 1, WEST); b(5, 1, WEST); b(6, 1, EAST); b(7, 1, EAST); b(8, 1, EAST); b(9, 1, SOUTH)
            b(1, 2, EAST); vca(2, 2, EAST, true); b(4, 2, EAST); b(5, 2, EAST); b(6, 2, NORTH); b(7, 2, EAST); b(8, 2, EAST); br(9, 2); b(10, 2, SOUTH)
            b(2, 3, SOUTH); b(4, 3, NORTH); b(6, 3, NORTH); b(7, 3, NORTH); b(9, 3, SOUTH); b(10, 3, SOUTH)
            b(0, 4, SOUTH); b(1, 4, WEST); b(2, 4, WEST); b(4, 4, NORTH); b(6, 4, NORTH); b(7, 4, NORTH); vca(8, 4, NORTH, false); br(9, 4); b(10, 4, SOUTH)
            b(0, 5, SOUTH); b(1, 5, EAST); b(2, 5, EAST); b(3, 5, SOUTH); b(4, 5, NORTH); vca(5, 5, NORTH, false); b(6, 5, NORTH); b(8, 5, NORTH); b(9, 5, WEST); b(10, 5, SOUTH)
            b(0, 6, SOUTH); b(1, 6, NORTH); b(3, 6, EAST); b(4, 6, EAST); b(5, 6, NORTH); b(10, 6, SOUTH)
            b(0, 7, SOUTH); b(1, 7, NORTH); vca(2, 7, NORTH, false); b(3, 7, NORTH); b(5, 7, SOUTH); vca(6, 7, NORTH, false); b(7, 7, SOUTH); b(10, 7, SOUTH)
            b(0, 8, EAST); b(1, 8, EAST); b(2, 8, NORTH); b(5, 8, SOUTH); b(6, 8, NORTH); br(7, 8); b(8, 8, WEST); b(9, 8, WEST); b(10, 8, WEST)
            b(5, 9, SOUTH); b(7, 9, SOUTH)
            b(6, 10, WEST); b(7, 10, WEST)
        },

        "cl_16_robospies" to sol {
            b(4, 1, SOUTH)
            b(4, 2, SOUTH); b(5, 2, WEST)
            b(4, 3, EAST); vca(5, 3, EAST, true)
            b(5, 4, SOUTH)
            b(5, 5, SOUTH)
            vca(3, 6, NORTH, false); b(4, 6, EAST); b(5, 6, SOUTH)
            b(3, 7, NORTH); b(4, 7, WEST); vca(5, 7, SOUTH, false)
            b(5, 8, WEST)
        },

        "cl_25_roborockets" to sol {
            wg(4, 1, SOUTH)
            b(3, 2, EAST); b(4, 2, SOUTH); b(5, 2, WEST)
            wa(3, 3, NORTH); vca(4, 3, SOUTH, true); br(5, 3); b(6, 3, EAST); b(7, 3, SOUTH)
            b(3, 4, SOUTH); b(4, 4, WEST); b(5, 4, NORTH); b(7, 4, SOUTH)
            b(3, 5, SOUTH); b(5, 5, NORTH); b(6, 5, WEST); wc(7, 5, WEST)
            b(3, 6, EAST); vgt(4, 6, EAST, true)
            b(4, 7, SOUTH)
        },

        "cl_26_roboplanes" to sol {
            wg(1, 1, SOUTH); b(2, 1, WEST); b(3, 1, WEST); b(4, 1, WEST)
            b(0, 2, EAST); b(1, 2, SOUTH); b(2, 2, WEST); b(3, 2, WEST)
            b(0, 3, NORTH); vca(1, 3, SOUTH, false); b(2, 3, EAST); br(3, 3); b(4, 3, EAST); b(5, 3, SOUTH)
            b(1, 4, SOUTH); b(3, 4, NORTH); b(4, 4, WEST); wc(5, 4, WEST)
            b(1, 5, EAST); vgt(2, 5, EAST, true)
            b(2, 6, SOUTH)
            b(2, 7, SOUTH)
            b(2, 8, EAST); b(3, 8, EAST)
        }
    )
}
