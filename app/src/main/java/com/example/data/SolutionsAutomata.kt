package com.example.data

import com.example.model.Direction.*
import com.example.model.GridCell
import com.example.model.GridPoint

internal object SolutionsAutomata {

    val byLevelId: Map<String, Map<GridPoint, GridCell>> = mapOf(
        "au_01_mod3" to sol {
            b(3, 1, SOUTH); b(4, 1, WEST); b(5, 1, WEST)
            b(3, 2, SOUTH)
            b(0, 3, SOUTH); vca(1, 3, NORTH, false); b(2, 3, SOUTH); b(3, 3, SOUTH); b(4, 3, SOUTH); vca(5, 3, NORTH, true); b(6, 3, SOUTH)
            b(0, 4, EAST); b(1, 4, NORTH); b(2, 4, EAST); br(3, 4); br(4, 4); b(5, 4, NORTH); b(6, 4, SOUTH)
            b(1, 5, NORTH); b(2, 5, WEST); br(3, 5); b(4, 5, WEST); b(5, 5, NORTH); b(6, 5, SOUTH)
            b(3, 6, SOUTH); b(4, 6, WEST); br(5, 6); b(6, 6, WEST)
            b(3, 7, EAST); b(4, 7, EAST); vca(5, 7, EAST, false); b(6, 7, SOUTH)
            b(4, 8, NORTH); b(5, 8, WEST); b(6, 8, SOUTH)
            b(6, 9, SOUTH)
            b(6, 10, WEST)
        },

        "au_02_no_aa" to sol {
            b(4, 1, SOUTH)
            b(4, 2, SOUTH)
            b(2, 3, EAST); b(3, 3, SOUTH); b(4, 3, WEST)
            b(2, 4, NORTH); vca(3, 4, SOUTH, true); b(4, 4, SOUTH)
            b(2, 5, NORTH); b(3, 5, SOUTH); b(4, 5, SOUTH)
            b(2, 6, NORTH); br(3, 6); vca(4, 6, SOUTH, true)
            b(3, 7, EAST); b(4, 7, SOUTH)
        },

        "au_03_even_c_odd_a" to sol {
            b(3, 1, SOUTH); b(4, 1, WEST); b(5, 1, WEST)
            b(3, 2, SOUTH); b(5, 2, NORTH); b(6, 2, WEST); b(7, 2, WEST); b(8, 2, WEST)
            b(3, 3, SOUTH); b(5, 3, EAST); b(6, 3, EAST); b(7, 3, SOUTH); b(8, 3, NORTH); vca(9, 3, NORTH, false); b(10, 3, SOUTH)
            b(3, 4, EAST); b(4, 4, EAST); vca(5, 4, EAST, false); b(7, 4, EAST); b(8, 4, EAST); b(9, 4, NORTH); b(10, 4, SOUTH)
            b(3, 5, NORTH); b(5, 5, EAST); b(6, 5, SOUTH); b(8, 5, NORTH); b(10, 5, SOUTH)
            b(3, 6, NORTH); b(6, 6, SOUTH); b(8, 6, NORTH); b(10, 6, SOUTH)
            b(3, 7, NORTH); b(5, 7, SOUTH); b(6, 7, WEST); vca(7, 7, NORTH, false); b(8, 7, NORTH); b(10, 7, SOUTH)
            b(3, 8, NORTH); b(4, 8, WEST); vca(5, 8, SOUTH, false); b(6, 8, EAST); b(7, 8, NORTH); b(8, 8, WEST); b(9, 8, WEST); b(10, 8, WEST)
            b(5, 9, SOUTH)
        },

        "au_04_double_blocks" to sol {
            b(4, 1, SOUTH)
            b(4, 2, SOUTH)
            vca(3, 3, NORTH, false); b(4, 3, SOUTH); b(5, 3, WEST)
            b(3, 4, NORTH); vca(4, 4, SOUTH, false); vca(5, 4, EAST, false)
            b(4, 5, SOUTH)
            b(4, 6, SOUTH)
            b(4, 7, SOUTH)
        },

        "au_05_mod5" to sol {
            b(3, 1, EAST); b(4, 1, EAST); b(5, 1, SOUTH)
            b(3, 2, NORTH); b(4, 2, WEST); vca(5, 2, SOUTH, false); b(6, 2, SOUTH)
            b(3, 3, NORTH); b(4, 3, WEST); b(5, 3, EAST); br(6, 3); b(7, 3, EAST); b(8, 3, EAST); b(9, 3, EAST); b(10, 3, SOUTH)
            b(4, 4, NORTH); b(6, 4, SOUTH); b(10, 4, SOUTH)
            b(0, 5, SOUTH); b(1, 5, WEST); b(2, 5, WEST); b(3, 5, EAST); vca(4, 5, EAST, false); b(6, 5, SOUTH); b(7, 5, EAST); b(8, 5, EAST); b(9, 5, SOUTH); b(10, 5, SOUTH)
            b(0, 6, SOUTH); b(2, 6, NORTH); br(3, 6); b(4, 6, WEST); b(6, 6, EAST); vca(7, 6, EAST, true); b(9, 6, SOUTH); b(10, 6, SOUTH)
            b(0, 7, SOUTH); vca(1, 7, NORTH, false); b(2, 7, SOUTH); b(3, 7, NORTH); b(4, 7, WEST); vca(5, 7, NORTH, false); b(6, 7, NORTH); b(7, 7, SOUTH); b(9, 7, SOUTH); b(10, 7, SOUTH)
            b(0, 8, EAST); b(1, 8, NORTH); b(2, 8, EAST); b(3, 8, EAST); br(4, 8); b(5, 8, NORTH); b(6, 8, WEST); b(7, 8, WEST); b(9, 8, SOUTH); b(10, 8, SOUTH)
            b(4, 9, NORTH); b(5, 9, WEST); b(6, 9, WEST); b(7, 9, WEST); b(8, 9, WEST); b(9, 9, WEST); b(10, 9, SOUTH)
            b(6, 10, WEST); b(7, 10, WEST); b(8, 10, WEST); b(9, 10, WEST); b(10, 10, WEST)
        },

        "au_09_duplicate" to sol {
            b(4, 1, SOUTH)
            b(2, 2, EAST); b(3, 2, EAST); br(4, 2); b(5, 2, SOUTH)
            b(2, 3, NORTH); wg(4, 3, SOUTH); b(5, 3, SOUTH)
            b(1, 4, SOUTH); br(2, 4); wa(3, 4, WEST); b(4, 4, SOUTH); b(5, 4, WEST)
            wa(1, 5, EAST); b(2, 5, NORTH); b(3, 5, NORTH); vca(4, 5, SOUTH, false); br(5, 5); wc(6, 5, EAST); b(7, 5, SOUTH)
            b(3, 6, SOUTH); b(4, 6, WEST); b(5, 6, NORTH); b(6, 6, WEST); wc(7, 6, WEST)
            vgt(2, 7, NORTH, true); br(3, 7); b(4, 7, SOUTH)
            b(2, 8, NORTH); b(3, 8, WEST)
        },

        // au_06_third_last (31x22, 425 parts)
        "au_06_third_last" to compactSol(
            "1:Be1-9,Bs10,Bw11-15",
            "2:Bn1,Be7-8,R9-10,Be11-13,Bs14,Bw15-28",
            "3:Bn1,Be2-6,R7,Be8,R9-10,Be11-13,R14,Be15-21,Bs22,Bn28",
            "4:Bn1-2,Bn7,Bn9,Bs10,Be11-12,R13-14,Be15-17,Bs18,Bw19-21,R22,Bw23-27,Bn28",
            "5:Bn1-2,Bs4,Bw5-6,R7,Bw8,R9-11,Bw12,R13-14,Bw15-17,R18,Bw19,Be21,R22,Be23-25,Bs26,Bn27-28",
            "6:Bn1-2,Bs4-5,Bw6,R7,Bw8,R9-11,Bw12,R13-14,Bw15,Be17,R18-19,Be20,R21-22,Be23-24,Bs25-26,Bn27-28",
            "7:Bn1-2,Bs4-5,Bn7,Bn9,Bs10,Bn11,Bn13,Bs14,Bn15,Bn17,Bs18,Bn19,Bn21,Bs22,Bs25-26,Bn27-28",
            "8:Bn1-2,Bs4-5,Bn7,1n8,Bn9,Bs10,Bn11,1n12,Bn13,Bs14,Bn15,1n16,Bn17,Bs18,Bn19,1n20,Bn21,Bs22,Bs25-26,Bn27-28",
            "9:Bn1-2,Bs4-5,Bn8,Bw9-10,Bn12,Bw13-14,Bn16,Bw17-18,Bn20,Bw21-22,Bs25-26,Bn27-28",
            "10:Bn1-2,Bs4-5,Be9-13,Bs14,Bw15-25,Bs26,Bn27-28",
            "11:Bn1-2,Be4,R5,Be6-8,R9,Be10-13,R14,Be15-17,Bs18,Bs26,Bn27-28",
            "12:Bn1-2,Be5-8,R9,Bs10,Bn11,Be13,R14,Be15-17,R18,Be19-21,Bs22,Bw23-26,Bn27-28",
            "13:Bn1,R2,Bw3-6,R7,Bw8,R9-11,Bw12,R13-14,Bw15-17,R18,Bw19-21,Bs22,Bn27-28",
            "14:Bn2,Bs3,Bw4-6,R7,Bw8,R9-11,Bw12,R13-14,Bw15-17,R18,Bw19-20,Bn21,Bs22,Bn27-28",
            "15:Bn2,R3,Bw4-6,R7-14,Bw15,R16,Bw17,Bs18,Be19,R20-22,Be23-26,R27,Bn28",
            "16:Bs3,Bn7-9,Bs10,Bn11-13,Bs14,Be15,R16-22,Be23-26,Bn27",
            "17:Bs3,Bn7-9,Bs10,Bn11-13,Bs14,Bn15-17,Bs18,Bn19-21,Bs22",
            "18:Bs3,Bn7,1n8,Bn9,Bs10,Bn11,1n12,Bn13,Bs14,Bn15,1n16,Bn17,Bs18,Bn19,1n20,Bn21,Bs22",
            "19:Bs3,Bn8,Bw9-10,Bn12,Bw13-14,Bn16,Bw17-18,Bn20,Bw21-22",
            "20:Be3-14,Bs15"
        ),

        // au_07_more_c (31x32, 565 parts)
        "au_07_more_c" to compactSol(
            "1:Be4-7,Bs8,Bw9-15",
            "2:Be1-3,R4,Be5-7,R8,Be9-17,Bs18,Bw19-21",
            "3:Bn1,Bn4,Bs8,Be9-10,R11,Be12-13,Bs14,Bw15-17,R18,Bw19,Bn21",
            "4:Bn1,Bn4,Bs8,Bn9,Bn11,Be13,R14,Be15-17,R18-19,Be20,R21,Bs22",
            "5:Bn1,Bn4,Be7,R8-9,Be10,R11,Bs12,Bn13,Bs14,Bs18,Bn19,Bn21,Bs22",
            "6:Bn1,Bs3,R4,Bw5-6,R7-9,Bw10,R11-14,Bw15-16,Bs18,Bn19,Be20,R21-22,Be23-26,Bs27",
            "7:Bn1,Bs3,Bn4,Bs5,Bw6,R7-9,Bw10,R11-14,Bw15,Bn16,Be17,R18-22,Be23-25,Bs26-27",
            "8:Bn1,Bs3,Bn4,Bs5,Bn7,Bs8,Bn9,Bn11,Bs12,Bn13,Bs14,Bn15-17,Bs18,Bn19-21,Bs22,Bs26-27",
            "9:Bn1,Bs3,Bn4,Bs5,Gn7,Bs8,Bn9,1n10,Bn11,Bs12,Cn13,Bs14,Bn15,1n16,Bn17,Bs18,Bn19,1n20,Bn21,Bs22,Bs26-27",
            "10:Bn1,Bs3,Bn4,Bs5,Bn7,Bw8,Bn10,Bw11-12,Bn13,Bw14,Bn16,Bw17-18,Bn20,Bw21-22,Bs26-27",
            "11:Bn1,Bs3,Bn4,Be5-9,Bs10,Bw11-21,Bs26-27",
            "12:Bn1,Bs3,Bn4-5,Be7-9,R10,Be11-20,R21,Bs22,Bs26-27",
            "13:Bn1,Bs3,Bn4-5,Bn7,Bs10,Bs12,Bw13-20,R21-22,Bw23-26,Bs27",
            "14:Bn1,Be3,R4-5,Be6,R7,Be8-9,R10,Be11,R12,Be13-15,Bs16,Bs20,R21-22,Bw23-27",
            "15:Bn1,Bn4-5,Bn7,Be8-9,R10,Be11,R12,Be13-15,R16,Be17-19,R20-22,Be23-27,Bs28",
            "16:Bn1,Bw2-3,R4-5,Bw6,R7-8,Bw9,R10,Bw11,Bs12,Be13-15,R16,Be17-19,R20-22,Be23-27,R28,Bs29",
            "17:Bs2,Bw3,R4-5,Bw6,R7-8,Bw9,Bs10,Bn11,Bs12,Bn13,Bs16,Be17-19,R20-22,Be23-24,Bs25,Bs28-29",
            "18:Bs2,Bn4-5,Bn7-9,Bs10,Bn11,Bs12,Bn13,Bs16,Bn17,Bs20,Bn21,Bs22,Bs25,Bs28-29",
            "19:Bs2,Bn4-5,Bn7,1n8,Bn9,Bs10,An11,Bs12,Bn13,2n14,Bs16,Bn17,2n18,Bs20,Cn21,Bs22,Bs25,Bs28-29",
            "20:Bs2,Bn4-5,Bn8,Bw9-10,Bn11,Bw12,Bn14,Bw15-16,Bn18,Bw19-20,Bn21,Bw22,Bs25,Bs28-29",
            "21:Be2-3,R4-5,Be6-8,Bs9,Bs13,Bw14-24,R25,Bw26-28,Bs29",
            "22:Bn4-5,Bs9,Bs13,Bs15,Bw16-24,R25,Bw26-29",
            "23:Bn4-5,Bs9,Bs13,Be14,R15,Be16-18,Bs19,Bw20,Bs25",
            "24:Bn4-5,Bs9,Bs13,Bn14,Bs15,Be18,R19-20,Bs21,Bs25",
            "25:Bn4-5,Bw6-8,R9,Bw10-12,R13-15,Bw16,Bn18,Bs19,Bn20,Bs21,Bs25",
            "26:Bn4,Bw5-7,R8-9,Bw10,Bs13,Bn14,Bs15,Bn16,Bn18,Bs19,Bn20,Bs21,Bs25",
            "27:Bn8,Bs9,Bn10,Bs13,Bn14,Bs15,Bn16,Bn18,Bs19,Bn20,Bs21,Bs25",
            "28:An8,Bs9,Bn10,2n11,Bs13,Gn14,Bs15,Bn16,1n17,Bn18,Bs19,An20,Bs21,Bs25",
            "29:Bn8,Bw9,Bn11,Bw12-13,Bn14,Bw15,Bn17,Bw18-19,Bn20,Bw21,Bs25",
            "30:Bs15,Bw16-25"
        ),

        // au_08_add_2 (47x43, 1314 parts)
        "au_08_add_2" to compactSol(
            "1:Bs6,Bw7-23",
            "2:Bs6,Be7-13,Bs14,Bw15-27,Be31-37,Bs38",
            "3:Bs6,Bn7,Be9-13,R14,Be15-17,Bs18,R19,Bw20-26,R27,Bw28-29,Bn31,Be35-37,R38,Be39,Bs40",
            "4:Be5,R6-7,Be8,R9,Bs10,Bs14,Be16-17,R18-19,Be20,R21,Be22-26,R27,Be28,R29,Be30,R31,Be32-33,Bs34,Bn35,Bs38,Bs40",
            "5:Bn5,Bs6,Bn7,Bn9,Bs10,Be12-13,R14,Be15,R16,Be17,R18-19,Be20,R21,Be22-25,Bs26,Bn27,Bn29,Bn31,Bs34,Bn35,Bs38,Bs40",
            "6:Bn5,Bs6,Bn7,Bn9,Bs10,Bn12,Bs14,Be15,R16,Be17,R18-19,Be20,R21,Be22-25,R26-27,Bs28,Bn29,Bn31,Bs34,Bn35,Bs38,Bs40",
            "7:Bn5,Bs6,Bn7,Bn9,Bs10,Bn12,Bs14,Bn15-16,Be17,R18-19,Be20,R21,Be22-25,R26-29,Bs30,Bn31,Bs34,Bn35,Bs38,Bs40",
            "8:Bn5,Bs6,Bn7,Bn9,Bs10,Be11,R12,Be13,R14-19,Bs20,Bn21,Be23-25,R26-31,Be32-33,R34-35,Bs36,Bs38,Bs40",
            "9:Bn5,Bs6,Bn7,Bn9,Bs10,Bn11-12,Be13,R14-21,Bs22,Bn23,Bs26,Bn27,Bs28,Bn29,Bs30,Bn31,Bs34,Bn35,Bs36,Bs38,Bs40",
            "10:Bs3,Bw4,R5-7,Bw8,R9-23,Bw24-25,R26-31,Bw32-33,R34-36,Bw37,Bs38,Be39,R40,Be41-42,Bs43",
            "11:Bs3,Bn5,Bs6,Bn7,Bn9,Bs10,Bn11-13,Bs14,Bn15-17,Bs18,Bn19,Bs20,Bn21,Bs22,Bn23,Bs26,Bn27,Bs28,Bn29,Bs30,Bn31,Bs34,Bn35,Bs36,Bn37,Bs38,Bn39,Bs40,Bs43",
            "12:Bs3,Gn5,Bs6,Bn7,1n8,Bn9,Bs10,Bn11,1n12,Bn13,Bs14,Bn15,1n16,Bn17,Bs18,Cn19,Bs20,Cn21,Bs22,Bn23,2n24,Bs26,An27,Bs28,An29,Bs30,Bn31,2n32,Bs34,Tn35,Bs36,Tn37,Bs38,Cn39,Bs40,Bs43",
            "13:Bs3,Bn5,Bw6,Bn8,Bw9-10,Bn12,Bw13-14,Bn16,Bw17-18,Bn19,Bw20,Bn21,Bw22,Bn24,Bw25-26,Bn27,Bw28,Bn29,Bw30,Bn32,Bw33-34,Bn35,Bw36,Bn37,Bw38,Bn39,Bw40,Bs43",
            "14:Bs3,Be5-7,Bs8,Bw9-43",
            "15:Bs3,Bn5,Be7,R8,Be9-11,Bs12,Bw13-45",
            "16:Be3-4,R5,Bs6,Bn7,Bs8,Be9-11,R12,Be13-15,Bs16,Bw17-33,Bn45",
            "17:Bn5,Bs6,Bn7,Bs8,Bn9,Be11,R12,Be13-15,R16,Be17-19,Bs20,Bw21-24,R25,Bw26-32,R33,Bw34-35,Bn45",
            "18:Bn5,Bs6,Bn7,Bs8,Bn9,Bn11,Bs12,Bs16,Be18-19,R20,Be21-24,R25,Be26,R27,Be28-32,R33,Be34,R35,Be36-39,Bs40,Bn45",
            "19:Bn5,Bs6,Bn7,Bs8,Bn9,Bn11,Bs12,Be14-15,R16,Be17,R18,Be19,R20,Be21-24,R25,Be26,R27,Be28-31,Bs32,Bn33,Bn35,Bs40,Bn45",
            "20:Bn5,Bs6,Bn7,Bs8,Bn9,Bn11,Bs12,Bn14,Bs16,Be17,R18,Be19,R20,Be21-24,R25,Be26,R27,Be28-31,R32-33,Bs34,Bn35,Bs40,Bn45",
            "21:Bn5,Bs6,Bn7,Bs8,Bn9,Bn11,Bs12,Bn14,Bs16,Bn17-18,Be19,R20,Be21-24,R25,Be26,R27,Be28-31,R32-35,Bs36,Bs40,Bn45",
            "22:Bn5,Bs6,Bn7,Bs8,Bn9,Be10,R11-12,Be13,R14,Be15,R16-20,Be21-23,Bs24,Bn25,Bn27,Bs32,Bn33,Bs34,Bn35,Bs36,Bs40,Bn45",
            "23:Bn5,Bs6,Bn7,Bs8,Bn9-11,Bs12,Be13,R14,Be15,R16-20,Be21-23,R24-25,Bs26,Bn27,Bs32,Bn33,Bs34,Bn35,Bs36,Bs40,Bn45",
            "24:Bn5,Bs6,Bn7,Bs8,Bn9-11,Bs12,Bn13-14,Be15,R16-20,Be21-23,R24-27,Bs28,Bs32,Bn33,Bs34,Bn35,Bs36,Bs40,Bn45",
            "25:Bs1,Bw2-4,R5-20,Bw21-23,R24-28,Bw29-31,R32-36,Bw37-39,Bs40,Bn45",
            "26:Bs1-2,Bw3-4,R5-20,Bw21-23,Bs24,Bn25,Bs26,Bn27,Bs28,Be31,R32-36,Be37-38,R39-40,Be41-43,Bs44,Bn45",
            "27:Bs1-2,Bn5,Bs6,Bn7,Bs8,Bn9-11,Bs12,Bn13-15,Bs16,Bn17-19,Bs20,Bn23,Bs24,Bn25,Bs26,Bn27,Bs28,Bn31,Bs32,Bn33,Bs34,Bn35,Bs36,Bn39,Bs40,Bs44,Bn45",
            "28:Bs1-2,An5,Bs6,Gn7,Bs8,Bn9,1n10,Bn11,Bs12,Bn13,1n14,Bn15,Bs16,Bn17,1n18,Bn19,Bs20,2n22,Bn23,Bs24,Cn25,Bs26,Cn27,Bs28,2n30,Bn31,Bs32,An33,Bs34,An35,Bs36,2n38,Bn39,Bs40,Bs44,Bn45",
            "29:Bs1-2,Bn5,Bw6,Bn7,Bw8,Bn10,Bw11-12,Bn14,Bw15-16,Bn18,Bw19-20,Bn22,Bw23-24,Bn25,Bw26,Bn27,Bw28,Bn30,Bw31-32,Bn33,Bw34,Bn35,Bw36,Bn38,Bw39-40,Bs44,Bn45",
            "30:Bs1,Be2-6,Bs7,Bs9,Bw10-44,Bn45",
            "31:Be1-6,R7,Be8,R9,Be10,Bs11,Be16-28,Bs29,Bw30-32,Be34-38,Bs39,Bn45",
            "32:Be6,R7,Be8,R9,Be10,R11,Be12-14,Bs15,R16,Bw17-20,Be27-28,R29-30,Be31,R32,Be33,R34,Be35-36,Bs37,Bs39,Bn45",
            "33:Bn6,Bs7,Bs9,Bn10,Bs11,Be13-14,R15-16,Be17,R18,Be19,R20,Be21-24,Bs25,Bn27,Be28,R29-30,Be31,R32,Bs33,Bn34,Bs37,Bs39,Bn45",
            "34:Bn6,Bs7,Be8,R9-11,Be12,R13,Be14,R15-16,Bs17,Bn18,Bn20,Bs25,Be26,R27-30,Bs31,Bn32,Bs33,Bn34,Bs37,Bs39,Bn45",
            "35:Bn6,Bs7,Bn8,Bs9,Bn10,Bs11,Be12,R13,Be14,R15-18,Bs19,Bn20,Bs25,Bn26-28,Bs29,Bn30,Bs31,Bn32,Bs33,Bn34,Bs37,Bs39,Bn45",
            "36:Bn6,Bs7,Bn8,Bs9,Bn10,Bs11,Bn12-13,Be14,R15-20,Bs21,Bs25,Bn26-28,Bs29,Bn30,Bs31,Bn32,Bs33,Bn34,Bs37,Bs39,Bn45",
            "37:Bs3,Bw4-5,R6-21,Bw22,Bs25,Bn26-28,Bs29,Bn30,Bs31,Bn32,Bs33,Bn34,Bs37,Be38,R39,Be40-44,Bn45",
            "38:Bs3,Bn6,Bs7,Bn8,Bs9,Bn10,Bs11,Bn12-14,Bs15,Bn16,Bs17,Bn18,Bs19,Bn20,Bs21,Bn22,Bs25,Bn26-28,Bs29,Bn30,Bs31,Bn32,Bs33,Bn34,Bs37,Bn38,Bs39",
            "39:Bs3,Cn6,Bs7,Tn8,Bs9,Cn10,Bs11,Bn12,1n13,Bn14,Bs15,An16,Bs17,Cn18,Bs19,An20,Bs21,Bn22,2n23,Bs25,Bn26,1n27,Bn28,Bs29,Cn30,Bs31,An32,Bs33,Bn34,2n35,Bs37,Gn38,Bs39",
            "40:Bs3,Bn6,Bw7,Bn8,Bw9,Bn10,Bw11,Bn13,Bw14-15,Bn16,Bw17,Bn18,Bw19,Bn20,Bw21,Bn23,Bw24-25,Bn27,Bw28-29,Bn30,Bw31,Bn32,Bw33,Bn35,Bw36-37,Bn38,Bw39",
            "41:Be3-22,Bs23"
        ),

        // au_10_dyck (31x24, 449 parts)
        "au_10_dyck" to compactSol(
            "1:Bs6,Bw7-29",
            "2:Be1-5,R6,Be7-23,Bs24,Bn29",
            "3:Bn1,Bs6,Be7-12,R13,Bs14,Bw15-19,Bs24,Bn29",
            "4:Bn1,Bs6,Bn7,Be8-12,R13-14,Be15-17,Bs18,Bn19,Bs24,Bn29",
            "5:Bn1,Bs6,Bn7-8,Be11-12,R13-14,Be15-17,R18-19,Bs20,Bs24,Bn29",
            "6:Bn1,Be5,R6-8,Be9,Bs10,Bn11,Bn13,Bs14,Bs18,Bn19,Bs20,Bs24,Bn29",
            "7:Bn1,Bs2,Bw3-4,R5-8,Bw9,R10-11,Bw12,R13-14,Bw15-17,R18-20,Bw21-23,Bs24,Bn29",
            "8:Bn1,Bs2-3,Bw4,R5-8,Bw9,R10-11,Bw12,R13-14,Bw15,Bs18,Bn19,Bs20,Be22,R23-24,Be25-27,Bs28,Bn29",
            "9:Bn1,Bs2-3,Bn5,Bs6,Bn7-8,Bs10,Bn11,Bn13,Bs14,Bn15,Bs18,Bn19,Bs20,Be21,R22-24,Be25-26,Bs27-28,Bn29",
            "10:Bn1,Bs2-3,Bn5,Bs6,Bn7-8,Bs10,Bn11,Bn13,Bs14,Bn15,Bs18,Bn19,Bs20,Bn21-23,Bs24,Bs27-28,Bn29",
            "11:Bn1,Bs2-3,Gn5,Bs6,Bn7,1n8,Bs10,Bn11,1n12,Bn13,Bs14,Bn15,2n16,Bs18,Cn19,Bs20,Bn21,1n22,Bn23,Bs24,Bs27-28,Bn29",
            "12:Bn1,Bs2-3,Bn5,Bw6,Bn8,Bw9-10,Bn12,Bw13-14,Bn16,Bw17-18,Bn19,Bw20,Bn22,Bw23-24,Bs27-28,Bn29",
            "13:Bn1,Bs2-3,Bs9,Bw10-27,Bs28,Bn29",
            "14:Bn1,Bs2-3,Be7-8,R9,Be10-15,R16,Be17-20,Bs21,Bs28,Bn29",
            "15:Bn1,Be2,R3,Be4-6,R7,Be8,R9,Be10,Bs11,Bs15,R16,Bw17-20,R21,Bw22-28,Bn29",
            "16:Bn1,Bs3,Be6,R7,Be8,R9,Be10,R11,Be12-14,R15-16,Bs17,Bs21,Bn29",
            "17:Bn1,Bs3,Bn6-7,Bs9,Bs11,Bs15,Bn16,Bs17,Be18-20,R21,Be22,Bs23,Bn29",
            "18:Bn1,Bw2,R3,Bw4-5,R6-7,Bw8,R9,Bw10,Bs11,Be12-14,R15-18,Be19-20,R21,Be22,R23,Be24-28,Bn29",
            "19:Bs3,Bn6-8,Bs9,Bn10,Bs11,Bn12,Bs15,Bn16,Bs17,Bn18,Bs21,Bn22,Bs23",
            "20:Bs3,Bn6,1n7,Bn8,Bs9,An10,Bs11,Bn12,2n13,Bs15,Cn16,Bs17,Bn18,2n19,Bs21,Cn22,Bs23",
            "21:Bs3,Bn7,Bw8-9,Bn10,Bw11,Bn13,Bw14-15,Bn16,Bw17,Bn19,Bw20-21,Bn22,Bw23",
            "22:Be3-14,Bs15"
        )
    )
}
