package com.example.data

import com.example.model.Direction.*
import com.example.model.GridCell
import com.example.model.GridPoint

internal object SolutionsProteins {

    val byLevelId: Map<String, Map<GridPoint, GridCell>> = mapOf(
        "pr_01_dipeptide" to sol {
            b(3, 1, EAST); b(4, 1, SOUTH)
            wm(3, 2, SOUTH); br(4, 2); b(5, 2, WEST)
            b(3, 3, SOUTH); b(4, 3, SOUTH); b(5, 3, NORTH)
            wk(2, 4, EAST); b(3, 4, SOUTH); b(4, 4, WEST); b(5, 4, NORTH)
            b(2, 5, NORTH); vca(3, 5, SOUTH, false); b(4, 5, EAST); b(5, 5, NORTH)
        },

        "pr_02_signal_met" to sol {
            b(4, 1, SOUTH)
            b(4, 2, SOUTH)
            wm(4, 3, EAST); b(5, 3, EAST); b(6, 3, SOUTH); b(7, 3, WEST)
            ws(3, 4, EAST); b(4, 4, EAST); b(5, 4, NORTH); vca(6, 4, SOUTH, false); b(7, 4, NORTH)
            b(3, 5, NORTH); b(4, 5, SOUTH); br(5, 5); b(6, 5, WEST)
            b(3, 6, NORTH); b(4, 6, SOUTH); wl(5, 6, NORTH)
            b(3, 7, NORTH); vgt(4, 7, SOUTH, false); b(5, 7, NORTH)
        },

        "pr_03_codons_base" to sol {
            b(1, 1, EAST); b(2, 1, EAST); b(3, 1, EAST); br(4, 1); b(5, 1, SOUTH)
            b(1, 2, NORTH); wp(3, 2, SOUTH); br(4, 2); br(5, 2); vca(6, 2, NORTH, false); b(7, 2, EAST); b(8, 2, SOUTH)
            b(1, 3, NORTH); b(3, 3, EAST); b(4, 3, SOUTH); wl(5, 3, SOUTH); b(6, 3, NORTH); b(7, 3, WEST); b(8, 3, SOUTH)
            b(1, 4, NORTH); b(4, 4, SOUTH); b(5, 4, WEST); ws(6, 4, WEST); br(7, 4); b(8, 4, WEST)
            b(0, 5, EAST); vca(1, 5, EAST, false); b(3, 5, SOUTH); vca(4, 5, SOUTH, false); br(5, 5); b(6, 5, EAST); b(7, 5, NORTH)
            b(0, 6, NORTH); b(1, 6, SOUTH); b(2, 6, EAST); br(3, 6); br(4, 6); b(5, 6, NORTH)
            b(0, 7, NORTH); b(1, 7, EAST); wk(2, 7, NORTH); b(3, 7, SOUTH); b(4, 7, SOUTH)
            b(0, 8, NORTH); b(1, 8, WEST); b(2, 8, WEST); b(3, 8, WEST)
        },

        "pr_05_ribosome" to sol {
            b(3, 1, EAST); b(4, 1, EAST); b(5, 1, EAST); b(6, 1, SOUTH); b(7, 1, WEST); b(8, 1, WEST); b(9, 1, WEST)
            wk(1, 2, EAST); b(2, 2, EAST); b(3, 2, NORTH); b(5, 2, SOUTH); vca(6, 2, SOUTH, false); b(7, 2, EAST); b(8, 2, EAST); br(9, 2); b(10, 2, SOUTH)
            b(1, 3, NORTH); b(2, 3, SOUTH); b(3, 3, WEST); b(4, 3, WEST); b(5, 3, WEST); b(6, 3, SOUTH); b(7, 3, EAST); b(8, 3, EAST); b(9, 3, NORTH); b(10, 3, SOUTH)
            b(1, 4, NORTH); vca(2, 4, SOUTH, false); b(4, 4, EAST); b(5, 4, SOUTH); b(6, 4, SOUTH); wp(7, 4, NORTH); br(8, 4); b(9, 4, WEST); b(10, 4, WEST)
            b(1, 5, SOUTH); b(2, 5, WEST); wm(4, 5, NORTH); b(5, 5, EAST); br(6, 5); b(7, 5, EAST); b(8, 5, NORTH)
            b(1, 6, SOUTH); b(4, 6, NORTH); wl(5, 6, NORTH); b(6, 6, SOUTH); wf(7, 6, NORTH); br(8, 6); b(9, 6, WEST); b(10, 6, WEST)
            b(1, 7, EAST); vgt(2, 7, EAST, false); b(3, 7, EAST); br(4, 7); br(5, 7); br(6, 7); b(7, 7, SOUTH); ww(8, 7, NORTH); b(10, 7, NORTH)
            b(2, 8, SOUTH); b(4, 8, NORTH); b(5, 8, NORTH); vgt(6, 8, SOUTH, true); br(7, 8); br(8, 8); b(9, 8, SOUTH); b(10, 8, NORTH)
            b(2, 9, EAST); b(3, 9, EAST); vgt(4, 9, EAST, false); b(5, 9, SOUTH); b(6, 9, SOUTH); b(7, 9, SOUTH); vgt(8, 9, WEST, true); b(9, 9, WEST); b(10, 9, NORTH)
            b(6, 10, WEST); b(7, 10, WEST); b(8, 10, EAST); b(9, 10, EAST); b(10, 10, NORTH)
        },

        "pr_06_stop" to sol {
            b(2, 1, SOUTH); b(3, 1, WEST); b(4, 1, WEST); b(5, 1, WEST)
            b(2, 2, SOUTH); b(3, 2, EAST); wk(4, 2, SOUTH); b(5, 2, NORTH); wl(6, 2, WEST)
            b(2, 3, SOUTH); br(3, 3); b(4, 3, WEST); b(5, 3, EAST); b(6, 3, NORTH)
            b(2, 4, EAST); vca(3, 4, EAST, true); b(4, 4, EAST); br(5, 4); b(6, 4, SOUTH)
            b(2, 5, NORTH); b(3, 5, SOUTH); b(4, 5, SOUTH); vgt(5, 5, WEST, true); b(6, 5, WEST)
            wp(2, 6, NORTH); b(3, 6, WEST); b(4, 6, SOUTH); b(5, 6, EAST); ww(6, 6, SOUTH)
            b(4, 7, SOUTH); b(5, 7, WEST); b(6, 7, WEST)
        },

        // pr_04_start_atg (29x20, 340 parts)
        "pr_04_start_atg" to compactSol(
            "1:Be4-6,Bs7,Bw8-26",
            "2:Bn4,Be6,R7-8,Be9-10,Bs11,R12,Bw13,R14,Bw15,R16,Bw17-19,R20,Bw21-22,Bn26",
            "3:Bn4,Be5,R6-8,Be9,R10-12,Be13,R14,Bs15,Bn16,Be18-19,R20,Be21,R22,Bs23,Bn26",
            "4:Bn4-6,Bs7,Bn8,Be9,R10-12,Be13,R14-16,Be17,R18,Bs19,Bn20,Bn22,Bs23,Bn26",
            "5:Bs2,Bw3,R4-12,Bw13,R14-16,Bw17,R18-20,Bw21,Bn22,Bs23,Bn26",
            "6:Bs2,Bn4-6,Bs7,Bn8-10,Bs11,Bn12,Bn14,Bs15,Bn16,Bn18,Bs19,Bn20-22,Bs23,Bn26",
            "7:Bs2,Bn4,1n5,Bn6,Bs7,Bn8,1n9,Bn10,Bs11,Bn12,2n13,Bn14,Bs15,Bn16,2n17,Bn18,Bs19,Bn20,1n21,Bn22,Bs23,Bn26",
            "8:Bs2,Bn5,Bw6-7,Bn9,Bw10-11,Bn13,Bw14-15,Bn17,Bw18-19,Bn21,Bw22-23,Bn26",
            "9:Bs2,Be9-13,Bs14,Bw15-21,Bn26",
            "10:Be2-7,Bs8,Bn9,Be12,R13-15,Be16,R17,Be18-19,Bs20,Bn21,Bn26",
            "11:Be5-7,R8-9,Bs10,Bn12-13,Bs14,Bn15,Bn17,Be19,R20-21,Bs22,Bn26",
            "12:Bn5,Bs8,Bn9,Bs10,Be11,R12-15,Bs16,Bn17,Bn19,Bs20,Bn21,Bs22,Bn26",
            "13:Bn5,Be7,R8-17,Be18,R19-22,Be23-25,Bn26",
            "14:Bs1,Bw2-4,R5,Bw6,R7-17,Bw18,Bn19,Bs20,Bn21,Bs22",
            "15:Bs1,Bn5,Bn7,Bs8,Bn9,Bs10,Bn11-13,Bs14,Bn15,Bs16,Bn17-19,Bs20,Bn21,Bs22",
            "16:Bs1,Bn5,2n6,Bn7,Bs8,Mn9,Bs10,Bn11,1n12,Bn13,Bs14,Pn15,Bs16,Bn17,2n18,Bn19,Bs20,Fn21,Bs22",
            "17:Bs1,Bn6,Bw7-8,Bn9,Bw10,Bn12,Bw13-14,Bn15,Bw16,Bn18,Bw19-20,Bn21,Bw22",
            "18:Be1-13,Bs14"
        ),

        // pr_07_disulfide (33x26, 589 parts)
        "pr_07_disulfide" to compactSol(
            "1:Be1-8,Bs9,Bw10-22",
            "2:Bn1,Be8,R9-10,Be11,R12,Bs13,Bw14-21,R22,Bw23-30",
            "3:Bn1,Be2-7,R8-10,Bs11,Bn12,Bs13,Be16-21,R22,Bs23,Bw24-29,R30,Bw31",
            "4:Bn1-2,Bn6,Be7,R8-13,Be14-15,R16,Bs17,Bn22,Bs23,Bn30-31",
            "5:Bn1-2,Bn6-8,Bs9,Bn10,Bs11,Bn12,Bs13,Be14-15,R16-17,Be18-20,Bs21,Bn22,Bs23,Bn30-31",
            "6:Bn1-2,Bn6-8,Bs9,Bn10,Bs11,Bn12,Bs13,Bn14,Bn16,Bs17,Be18-20,R21-23,Be24,Bs25,Bn30-31",
            "7:Bn1-2,Bs3,Bw4-5,R6-14,Bw15,R16-18,Bw19,Bs21,Bn22,Bs23,Be24,R25,Be26-28,Bs29,Bn30-31",
            "8:Bn1-2,Bs3-4,Bw5,R6-14,Bw15,Bn16,Bs17,Bn18-19,Be20,R21-25,Be26-27,Bs28-29,Bn30-31",
            "9:Bn1-2,Bs3-4,Bn6-8,Bs9,Bn10,Bs11,Bn12,Bs13,Bn14-16,Bs17,Bn18-20,Bs21,Bn22,Bs23,Bn24,Bs25,Bs28-29,Bn30-31",
            "10:Bn1-2,Bs3-4,Bn6,1n7,Bn8,Bs9,Pn10,Bs11,Kn12,Bs13,Bn14,2n15,Bn16,Bs17,Bn18,1n19,Bn20,Bs21,Fn22,Bs23,Zn24,Bs25,Bs28-29,Bn30-31",
            "11:Bn1-2,Bs3-4,Bn7,Bw8-9,Bn10,Bw11,Bn12,Bw13,Bn15,Bw16-17,Bn19,Bw20-21,Bn22,Bw23,Bn24,Bw25,Bs28-29,Bn30-31",
            "12:Bn1-2,Bs3-4,Bs7,Bw8-28,Bs29,Bn30-31",
            "13:Bn1-2,Be3,R4,Be5-6,R7,Be8-10,Bs11,Bs13,Bw14-29,Bn30-31",
            "14:Bn1-2,Bs4,Bs7,Be9-10,R11,Be12,R13,Be14-20,Bs21,Bn30-31",
            "15:Bn1-2,Bs4,Be6,R7,Be8,R9,Be10,R11,Be12,R13,Be14,Bs15,Be18-20,R21,Be22,Bs23,Bn30-31",
            "16:Bn1-2,Bs4,Bn6,Bs7,Be8,R9,Be10,R11,Be12,R13,Be14,R15,Be16,Bs17,Bn18,Be20,R21,Be22,R23,Be24,Bs25,Bn30-31",
            "17:Bn1-2,Bs4,Bn6,Bs7,Bn8-9,Be10,R11,Be12,R13,Be14,R15,Be16,R17-18,Bs19,Bn20,Bs21,Bs23,Bs25,Bn30-31",
            "18:Bn1-2,Bs4,Bw5,R6-11,Bw12,R13,Bw14,R15,Bw16,R17-21,Bw22,R23,Bw24,Bs25,Bn30-31",
            "19:Bn1-2,Bw3,R4,Bw5,R6-11,Bw12,Bs13,Be14,R15,Be16,R17-21,Be22,R23-25,Be26-29,Bn30-31",
            "20:Bn1,Bw2-3,R4,Bw5,R6-15,Bw16,Bs17,Bn18,Bs19,Bn20,Bs21,Be22,R23-25,Be26-30,Bn31",
            "21:Bs4,Bn6,Bs7,Bn8-10,Bs11,Bn12,Bs13,Bn14,Bs15,Bn16,Bs17,Bn18,Bs19,Bn20,Bs21,Bn22,Bs23,Bn24,Bs25",
            "22:Bs4,Zn6,Bs7,Bn8,2n9,Bn10,Bs11,Hn12,Bs13,Hn14,Bs15,Wn16,Bs17,Zn18,Bs19,Zn20,Bs21,Hn22,Bs23,Hn24,Bs25",
            "23:Bs4,Bn6,Bw7,Bn9,Bw10-11,Bn12,Bw13,Bn14,Bw15,Bn16,Bw17,Bn18,Bw19,Bn20,Bw21,Bn22,Bw23,Bn24,Bw25",
            "24:Be4-15,Bs16"
        ),

        // pr_08_complexe (41x39, 1012 parts)
        "pr_08_complexe" to compactSol(
            "1:Be7-9,Bs10,Bw11-29",
            "2:Bn7,Be9,R10-11,Be12-13,Bs14,R15,Bw16,R17,Bw18,R19,Bw20-22,R23,Bw24-25,Be27-28,R29,Be30-31,Bs32",
            "3:Bn7,Be8,R9-11,Be12,R13-15,Be16,R17,Bs18,Bn19,Bn23,Be24,R25,Be26,R27,Be28,R29,Bs30,Bs32",
            "4:Bn7-9,Bs10,Bn11,Be12,R13-15,Be16,R17-19,Be20-21,Bs22,Bn23-25,Bn27,Bn29,Bs30,Bs32",
            "5:Bn7-9,Bs10,Bn11-13,Bs14,Bn15,Bn17,Bs18,Bn19,Be21,R22-25,Bs26,Bn27,Bn29,Bs30,Bs32",
            "6:Bs5,Bw6,R7-15,Bw16,R17-19,Bw20,R21-27,Bw28,R29-30,Bw31,Bs32",
            "7:Bs5,Bn7-9,Bs10,Bn11-13,Bs14,Bn15,Bn17,Bs18,Bn19,Bn21,Bs22,Bn23-25,Bs26,Bn27,Bn29,Bs30,Bn31,Bs32",
            "8:Bs5,Bn7,1n8,Bn9,Bs10,Bn11,1n12,Bn13,Bs14,Bn15,2n16,Bn17,Bs18,Bn19,2n20,Bn21,Bs22,Bn23,1n24,Bn25,Bs26,Bn27,2n28,Bn29,Bs30,Mn31,Bs32",
            "9:Bs5,Bn8,Bw9-10,Bn12,Bw13-14,Bn16,Bw17-18,Bn20,Bw21-22,Bn24,Bw25-26,Bn28,Bw29-30,Bn31,Bw32",
            "10:Be2-4,R5,Be6-12,Bs13,Bw14-28",
            "11:Be1,R2,Be3-4,R5,Be6-7,R8,Be9-12,R13,Be14-22,Bs23,Bn28",
            "12:Bn1-2,Bs5,Bn8,Be10-12,R13,Be14,Bs15,R16,Bw17-22,R23,Bw24-27,R28,Bw29-30",
            "13:Bn1-2,Be5-7,R8,Be9,R10,Bs11,Bw12,R13,Bw14,Bs15,Bn16,Be18-22,R23,Be24-26,Bs27,R28,Bw29,R30,Bw31-38",
            "14:Bn1-2,Bn5,Bn8,Be9,R10-16,Be17,R18,Bs19,Be22,R23,Be24-26,R27-28,Be29,R30,Bs31,Bn38",
            "15:Bn1-2,Bn5,Bn8-10,Bs11,Bn12,Bs13,Bn14,Bs15,Bn16,Bn18,Bs19,Be20-21,R22-23,Be24-26,R27-28,Bs29,Bn30,Bs31,Bn38",
            "16:Bn1-2,Bs3,Bw4,R5,Bw6-7,R8-16,Bw17,R18-20,Bw21,R22-23,Bw24-26,Bs27,Bn28,Bs29,Bn30,Bs31,Bn38",
            "17:Bn1-2,Bs3,Bn5,Bn8-10,Bs11,Bn12,Bs13,Bn14,Bs15,Bn16,Be17,R18-20,Be21,R22-23,Be24-25,R26-31,Be32-34,Bs35,Bn38",
            "18:Bn1-2,Bs3-4,R5,Bw6-7,R8-20,Bw21,Bn22,Bs23,Be24-25,R26-31,Be32-34,R35,Bs36,Bn38",
            "19:Bn1-2,Bs3-4,Bn5,Bn8-10,Bs11,Bn12,Bs13,Bn14,Bs15,Bn16-18,Bs19,Bn20-22,Bs23,Bn24,Be25,R26-31,Be32-34,R35-36,Bs37,Bn38",
            "20:Bn1-2,Bs3-4,Bn5,Bn8-10,Bs11,Bn12,Bs13,Bn14,Bs15,Bn16-18,Bs19,Bn20-22,Bs23,Bn24-26,Bs27,Bn28,Bs29,Bn30,Bs31,Bs35-37,Bn38",
            "21:Bn1-2,Bs3-4,Bn5,Bn8,1n9,Bn10,Bs11,Pn12,Bs13,Kn14,Bs15,Bn16,2n17,Bn18,Bs19,Bn20,1n21,Bn22,Bs23,Bn24,1n25,Bn26,Bs27,Ln28,Bs29,Ln30,Bs31,Bs35-37,Bn38",
            "22:Bn1-2,Bs3-4,Bn5,Bn9,Bw10-11,Bn12,Bw13,Bn14,Bw15,Bn17,Bw18-19,Bn21,Bw22-23,Bn25,Bw26-27,Bn28,Bw29,Bn30,Bw31,Bs35-37,Bn38",
            "23:Bn1-2,Bs3,Be4,R5,Be6-10,Bs11,Bs13,Bw14-34,R35,Bw36,Bs37,Bn38",
            "24:Bn1-2,Be3-4,R5,Be6-10,R11,Be12,R13,Be14,Bs15,Bs19,Bw20-34,R35,Bw36-37,Bn38",
            "25:Bn1-2,Bn5,Be9-10,R11,Be12,R13,Be14,R15,Be16-18,R19,Be20-24,Bs25,Bs35,Bn38",
            "26:Bn1-2,Bn5,Bn9,Bs11,Bs13,Bs15,Be17-18,R19,Be20-24,R25,Be26-30,Bs31,Bs35,Bn38",
            "27:Bn1-2,Bn5,Be8,R9,Be10,R11,Be12,R13,Be14,R15,Be16,R17,Be18,R19,Be20,Bs21,Bs25,Bs31,Bs35,Bn38",
            "28:Bn1-2,Bn5,Bn8-9,Be10,R11,Be12,R13,Be14,R15,Be16,R17,Be18,R19,Be20,R21,Be22,Bs23,Bs25,Bs31,Bs35,Bn38",
            "29:Bn1-2,Bn5,Bn8-10,Bs11,Bs13,Bs15,Be16,R17,Be18,R19,Be20,R21,Be22,R23,Be24,R25,Be26,Bs27,Bs31,Bs35,Bn38",
            "30:Bn1-2,Bn5,Bn8-10,Bs11,Bs13,Bs15,Bn16-17,Be18,R19,Be20,R21,Be22,R23,Be24,R25,Be26,R27,Be28,Bs29,Bs31,Bs35,Bn38",
            "31:Bn1,R2,Bw3-4,R5,Bw6-7,R8-11,Bw12,R13,Bw14,R15-19,Bw20,R21,Bw22,R23,Bw24,R25,Bw26,Bs27,Bs29,Bs31,Bs35,Bn38",
            "32:Bn2,Bw3-4,R5,Bw6-7,R8-11,Bw12,Bs13,Be14,R15-19,Be20,R21,Be22,R23,Be24,R25-27,Be28,R29,Be30,R31,Be32-34,Bs35,Bn38",
            "33:Bn5,Bw6-7,R8-19,Bw20,Bs21,Be22,R23-27,Be28,R29-31,Be32-34,R35,Be36-37,Bn38",
            "34:Bn8-10,Bs11,Bn12,Bs13,Bn14,Bs15,Bn16-18,Bs19,Bn20,Bs21,Bn22,Bs23,Bn24,Bs25,Bn26,Bs27,Bn28,Bs29,Bn30,Bs31,Bs35",
            "35:Bn8,2n9,Bn10,Bs11,Fn12,Bs13,Sn14,Bs15,Bn16,2n17,Bn18,Bs19,Zn20,Bs21,Ln22,Bs23,Ln24,Bs25,Fn26,Bs27,Fn28,Bs29,Fn30,Bs31,Bs35",
            "36:Bn9,Bw10-11,Bn12,Bw13,Bn14,Bw15,Bn17,Bw18-19,Bn20,Bw21,Bn22,Bw23,Bn24,Bw25,Bn26,Bw27,Bn28,Bw29,Bn30,Bw31,Bs35",
            "37:Bs20,Bw21-35"
        )
    )
}
