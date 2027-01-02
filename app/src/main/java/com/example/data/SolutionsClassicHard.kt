package com.example.data

import com.example.model.Direction.*
import com.example.model.GridCell
import com.example.model.GridPoint

internal object SolutionsClassicHard {

    val byLevelId: Map<String, Map<GridPoint, GridCell>> = mapOf(
        "cl_17_androids" to sol {
            wg(5, 1, SOUTH); b(6, 1, SOUTH); b(7, 1, WEST); b(8, 1, WEST)
            b(4, 2, SOUTH); br(5, 2); vca(6, 2, SOUTH, mirrored = false); wc(7, 2, NORTH); b(8, 2, NORTH)
            b(3, 3, SOUTH); b(4, 3, WEST); b(5, 3, SOUTH); b(8, 3, NORTH)
            vca(3, 4, SOUTH, mirrored = true); wa(4, 4, NORTH); b(5, 4, SOUTH); b(8, 4, NORTH)
            wg(2, 5, SOUTH); vgt(3, 5, SOUTH, mirrored = true); b(5, 5, SOUTH); b(8, 5, NORTH)
            b(2, 6, SOUTH); b(5, 6, SOUTH); b(8, 6, NORTH)
            b(2, 7, EAST); b(3, 7, EAST); b(4, 7, SOUTH); b(5, 7, WEST); b(8, 7, NORTH)
            vca(4, 8, SOUTH, mirrored = false); b(5, 8, EAST); b(6, 8, EAST); b(7, 8, EAST); b(8, 8, NORTH)
            vgt(4, 9, SOUTH, mirrored = false); b(5, 9, SOUTH)
        },

        "cl_18_robochildren" to sol {
            b(0, 1, EAST); b(1, 1, SOUTH); b(2, 1, WEST); b(3, 1, WEST); b(4, 1, WEST); wg(5, 1, SOUTH)
            wa(0, 2, NORTH); vca(1, 2, SOUTH, mirrored = false); b(2, 2, EAST); b(3, 2, EAST); br(4, 2); br(5, 2); b(6, 2, EAST); b(7, 2, EAST); b(8, 2, EAST); b(9, 2, SOUTH); b(10, 2, WEST)
            b(2, 3, NORTH); b(4, 3, NORTH); b(5, 3, SOUTH); wa(8, 3, NORTH); vca(9, 3, SOUTH, mirrored = false); wc(10, 3, NORTH)
            b(1, 4, EAST); b(2, 4, NORTH); b(3, 4, SOUTH); br(4, 4); b(5, 4, WEST); b(6, 4, WEST); b(7, 4, WEST); wg(8, 4, WEST); vgt(9, 4, SOUTH, mirrored = true)
            b(1, 5, NORTH); b(2, 5, EAST); br(3, 5); br(4, 5); b(5, 5, EAST); b(6, 5, EAST); b(7, 5, SOUTH)
            b(1, 6, NORTH); b(2, 6, NORTH); vca(3, 6, SOUTH, mirrored = true); b(4, 6, NORTH); b(7, 6, EAST); b(8, 6, SOUTH)
            b(1, 7, NORTH); vgt(3, 7, SOUTH, mirrored = false); b(4, 7, EAST); b(5, 7, SOUTH); wc(7, 7, NORTH); vca(8, 7, SOUTH, mirrored = true); b(9, 7, SOUTH)
            b(1, 8, NORTH); b(5, 8, SOUTH); b(9, 8, SOUTH)
            b(1, 9, NORTH); b(2, 9, WEST); b(3, 9, WEST); b(4, 9, WEST); br(5, 9); b(6, 9, WEST); b(7, 9, WEST); b(8, 9, WEST); b(9, 9, WEST)
        },

        "cl_27_rocketplanes" to sol {
            b(1, 1, EAST); b(2, 1, SOUTH); b(3, 1, WEST); b(4, 1, WEST); wg(5, 1, SOUTH)
            wa(1, 2, NORTH); vca(2, 2, SOUTH, mirrored = false); wc(3, 2, NORTH); b(4, 2, NORTH); b(5, 2, SOUTH); b(6, 2, EAST); b(7, 2, EAST); b(8, 2, SOUTH); b(9, 2, WEST)
            wa(1, 3, SOUTH); vgt(2, 3, SOUTH, mirrored = true); b(4, 3, NORTH); br(5, 3); br(6, 3); wc(7, 3, WEST); vca(8, 3, SOUTH, mirrored = true); wa(9, 3, NORTH)
            wg(1, 4, SOUTH); b(4, 4, EAST); br(5, 4); b(6, 4, NORTH); vgt(8, 4, SOUTH, mirrored = false); wa(9, 4, SOUTH)
            b(1, 5, SOUTH); b(4, 5, NORTH); b(5, 5, SOUTH); b(9, 5, SOUTH)
            b(1, 6, EAST); b(2, 6, EAST); b(3, 6, EAST); br(4, 6); b(5, 6, SOUTH); b(6, 6, WEST); b(9, 6, SOUTH)
            b(4, 7, NORTH); vca(5, 7, SOUTH, mirrored = false); wc(6, 7, NORTH); b(9, 7, SOUTH)
            b(4, 8, SOUTH); vgt(5, 8, SOUTH, mirrored = true); b(9, 8, SOUTH)
            b(4, 9, SOUTH); b(9, 9, SOUTH)
            b(4, 10, EAST); b(6, 10, WEST); b(7, 10, WEST); b(8, 10, WEST); b(9, 10, WEST)
        },

        "cl_21_teachers" to sol {
            wg(5, 1, SOUTH)
            b(5, 2, EAST); b(6, 2, SOUTH)
            b(0, 3, EAST); b(1, 3, EAST); b(2, 3, EAST); b(3, 3, EAST); b(4, 3, SOUTH); b(5, 3, WEST); b(6, 3, SOUTH)
            vca(0, 4, WEST, mirrored = false); b(1, 4, WEST); b(3, 4, SOUTH); vca(4, 4, SOUTH, mirrored = true); wa(5, 4, NORTH); b(6, 4, SOUTH)
            wc(0, 5, EAST); b(1, 5, NORTH); b(3, 5, SOUTH); b(6, 5, SOUTH)
            b(1, 6, NORTH); b(3, 6, EAST); b(4, 6, EAST); b(5, 6, EAST); br(6, 6); b(7, 6, EAST); b(8, 6, EAST); vca(9, 6, EAST, mirrored = true); vgt(10, 6, EAST, mirrored = true)
            b(1, 7, NORTH); b(3, 7, SOUTH); b(4, 7, WEST); b(5, 7, WEST); b(6, 7, SOUTH); b(8, 7, NORTH); wc(9, 7, WEST); wg(10, 7, SOUTH)
            b(1, 8, NORTH); b(2, 8, WEST); vca(3, 8, SOUTH, mirrored = true); b(5, 8, NORTH); b(6, 8, WEST); b(7, 8, WEST); b(8, 8, WEST); b(9, 8, WEST); b(10, 8, WEST)
            vgt(3, 9, SOUTH, mirrored = false); b(4, 9, EAST); b(5, 9, SOUTH)
        },

        "cl_28_robomecha" to sol {
            wg(5, 1, SOUTH); wc(7, 1, SOUTH); wg(8, 1, WEST); vgt(9, 1, NORTH, mirrored = false)
            b(0, 2, EAST); b(1, 2, EAST); b(2, 2, EAST); b(3, 2, EAST); b(4, 2, SOUTH); b(5, 2, SOUTH); b(7, 2, SOUTH); wc(8, 2, SOUTH); vca(9, 2, NORTH, mirrored = true); wc(10, 2, SOUTH)
            b(0, 3, NORTH); wa(1, 3, EAST); b(2, 3, SOUTH); b(3, 3, SOUTH); br(4, 3); b(5, 3, WEST); b(6, 3, SOUTH); br(7, 3); b(8, 3, WEST); b(9, 3, NORTH); b(10, 3, WEST)
            vgt(0, 4, WEST, mirrored = true); vca(1, 4, WEST, mirrored = false); b(2, 4, WEST); br(3, 4); br(4, 4); b(5, 4, WEST); br(6, 4); b(7, 4, WEST); b(8, 4, WEST); b(9, 4, NORTH)
            wc(1, 5, EAST); b(2, 5, NORTH); b(3, 5, SOUTH); b(4, 5, SOUTH); b(6, 5, SOUTH); b(7, 5, EAST); br(8, 5); b(9, 5, NORTH)
            b(0, 6, EAST); b(1, 6, EAST); b(2, 6, EAST); br(3, 6); br(4, 6); b(5, 6, EAST); b(6, 6, SOUTH); b(7, 6, NORTH); b(8, 6, NORTH)
            b(0, 7, NORTH); b(1, 7, SOUTH); b(2, 7, WEST); b(3, 7, WEST); b(4, 7, SOUTH); b(5, 7, EAST); br(6, 7); b(7, 7, NORTH); wa(8, 7, NORTH)
            b(0, 8, NORTH); vca(1, 8, SOUTH, mirrored = false); b(2, 8, EAST); b(3, 8, EAST); br(4, 8); b(5, 8, NORTH); b(6, 8, SOUTH); wa(7, 8, NORTH); wg(8, 8, NORTH)
            vgt(1, 9, SOUTH, mirrored = false); b(2, 9, EAST); b(3, 9, EAST); b(4, 9, SOUTH); b(6, 9, EAST); vca(7, 9, EAST, mirrored = false); vgt(8, 9, EAST, mirrored = false)
            b(4, 10, EAST); b(6, 10, NORTH); wa(7, 10, WEST)
        },

        "cl_29_seraphim" to sol {
            vgt(1, 0, NORTH, false); wt(2, 0, EAST); b(3, 0, EAST); b(4, 0, EAST); b(5, 0, SOUTH); b(9, 0, EAST); b(10, 0, EAST); b(11, 0, EAST); b(12, 0, SOUTH)
            wc(0, 1, EAST); vca(1, 1, NORTH, false); wa(2, 1, EAST); b(3, 1, EAST); b(4, 1, SOUTH); b(5, 1, SOUTH); wt(6, 1, SOUTH); b(7, 1, SOUTH); b(8, 1, WEST); br(9, 1); b(10, 1, WEST); b(12, 1, SOUTH)
            b(1, 2, NORTH); b(4, 2, SOUTH); b(5, 2, EAST); b(6, 2, EAST); br(7, 2); b(8, 2, EAST); vca(9, 2, EAST, false); vgt(10, 2, EAST, false); b(12, 2, SOUTH)
            b(1, 3, NORTH); vca(2, 3, NORTH, false); b(4, 3, SOUTH); b(5, 3, SOUTH); b(6, 3, WEST); br(7, 3); b(8, 3, WEST); b(9, 3, WEST); b(12, 3, SOUTH)
            b(1, 4, NORTH); b(2, 4, NORTH); b(3, 4, WEST); b(4, 4, SOUTH); b(5, 4, SOUTH); b(6, 4, SOUTH); b(7, 4, WEST); wa(10, 4, EAST); b(11, 4, SOUTH); b(12, 4, WEST)
            b(1, 5, NORTH); b(2, 5, WEST); br(3, 5); b(4, 5, WEST); br(5, 5); br(6, 5); b(7, 5, WEST); vgt(9, 5, WEST, false); vca(10, 5, WEST, false); b(11, 5, WEST)
            b(0, 6, SOUTH); b(1, 6, WEST); b(2, 6, WEST); br(3, 6); b(4, 6, WEST); b(5, 6, WEST); b(6, 6, SOUTH); b(7, 6, NORTH); wg(9, 6, SOUTH); wc(10, 6, NORTH)
            b(0, 7, SOUTH); b(2, 7, EAST); br(3, 7); b(4, 7, SOUTH); b(5, 7, SOUTH); br(6, 7); br(7, 7); b(8, 7, WEST); b(9, 7, WEST)
            b(0, 8, SOUTH); wc(1, 8, WEST); wg(2, 8, NORTH); b(3, 8, NORTH); br(4, 8); b(5, 8, WEST); b(6, 8, EAST); br(7, 8); b(8, 8, EAST); b(9, 8, EAST); b(10, 8, SOUTH)
            b(0, 9, EAST); vca(1, 9, EAST, false); vgt(2, 9, EAST, false); b(4, 9, SOUTH); b(6, 9, SOUTH); br(7, 9); b(8, 9, WEST); b(9, 9, WEST); b(10, 9, SOUTH)
            b(0, 10, NORTH); wa(1, 10, SOUTH); b(3, 10, SOUTH); vca(4, 10, SOUTH, false); b(6, 10, SOUTH); b(7, 10, NORTH); vgt(9, 10, WEST, false); b(10, 10, WEST)
            b(0, 11, NORTH); b(1, 11, WEST); b(3, 11, SOUTH); b(5, 11, EAST); br(6, 11); b(7, 11, NORTH)
            b(3, 12, EAST); b(4, 12, EAST); b(5, 12, NORTH)
        },

        "cl_13_officers" to sol {
            b(1, 0, SOUTH); b(2, 0, WEST); b(3, 0, WEST)
            b(7, 0, EAST); b(8, 0, EAST); b(9, 0, SOUTH)
            wa(0, 1, EAST); b(1, 1, SOUTH); b(3, 1, NORTH); wg(5, 1, SOUTH); b(7, 1, NORTH); b(9, 1, SOUTH); wc(10, 1, WEST)
            b(0, 2, NORTH); vca(1, 2, SOUTH, false); wa(2, 2, SOUTH); b(3, 2, NORTH); wt(5, 2, SOUTH); b(7, 2, NORTH); wc(8, 2, SOUTH); vca(9, 2, SOUTH, false); b(10, 2, NORTH)
            wg(0, 3, SOUTH); vgt(1, 3, SOUTH, true); b(2, 3, SOUTH); b(3, 3, NORTH); b(5, 3, SOUTH); b(6, 3, WEST); br(7, 3); b(8, 3, SOUTH); vgt(9, 3, SOUTH, false); wg(10, 3, SOUTH)
            wc(0, 4, SOUTH); b(2, 4, SOUTH); b(3, 4, NORTH); b(4, 4, WEST); vca(5, 4, SOUTH, false); br(6, 4); b(7, 4, NORTH); b(8, 4, SOUTH); wa(10, 4, SOUTH)
            b(0, 5, EAST); b(1, 5, SOUTH); b(2, 5, SOUTH); b(3, 5, NORTH); b(4, 5, WEST); br(5, 5); br(6, 5); br(7, 5); b(8, 5, WEST); b(9, 5, SOUTH); b(10, 5, WEST)
            b(0, 6, EAST); b(1, 6, SOUTH); b(2, 6, EAST); b(3, 6, EAST); b(4, 6, EAST); br(5, 6); br(6, 6); b(7, 6, NORTH); b(9, 6, SOUTH); b(10, 6, WEST)
            wa(0, 7, NORTH); vca(1, 7, SOUTH, false); b(3, 7, SOUTH); wc(4, 7, WEST); vgt(5, 7, SOUTH, true); b(6, 7, NORTH); vca(9, 7, SOUTH, true); wa(10, 7, NORTH)
            vgt(1, 8, EAST, false); b(3, 8, SOUTH); br(4, 8); b(5, 8, WEST); b(6, 8, NORTH); vgt(9, 8, WEST, true)
            wt(1, 9, EAST); b(2, 9, EAST); b(3, 9, EAST); vca(4, 9, EAST, false); vgt(5, 9, EAST, false); b(6, 9, NORTH); b(7, 9, WEST); b(8, 9, WEST); wt(9, 9, WEST)
            b(3, 10, NORTH); wa(4, 10, WEST)
        },

        // cl_14_generals (43x39, 1016 parts)
        "cl_14_generals" to compactSol(
            "1:Bs6,Bw7-21",
            "2:Bs6,Be9-15,Bs16,Bw17-29",
            "3:Be5,R6,Be7,Bs8,Bn9,Be11-15,R16,Be17-19,Bs20,R21,Bw22-28,R29,Bw30-31",
            "4:Be3-4,R5-6,Be7,R8-9,Be10,R11,Bs12,Bs16,Be18-19,R20-21,Be22,R23,Be24-28,R29,Be30,R31,Be32-35,Bs36",
            "5:Bn3,Bn5,Bs6,Bn7,Bs8,Bn9,Bn11,Bs12,Be14-15,R16,Be17,R18,Be19,R20-21,Be22,R23,Be24-27,Bs28,Bn29,Bn31,Bs36",
            "6:Bn3,Bn5,Bs6,Bn7,Bs8,Bn9,Bn11,Bs12,Bn14,Bs16,Be17,R18,Be19,R20-21,Be22,R23,Be24-27,R28-29,Bs30,Bn31,Bs36",
            "7:Bn3,Bn5,Bs6,Bn7,Bs8,Bn9,Bn11,Bs12,Bn14,Bs16,Bn17-18,Be19,R20-21,Be22,R23,Be24-27,R28-31,Bs32,Bs36",
            "8:Bn3,Bn5,Bs6,Bn7,Bs8,Bn9,Bn11,Bs12,Be13,R14,Be15,R16-21,Bs22,Bn23,Bs28,Bn29,Bs30,Bn31,Bs32,Bs36",
            "9:Bn3,Bn5,Bs6,Bn7,Bs8,Bn9,Bn11,Bs12,Bn13-14,Be15,R16-23,Bs24,Bs28,Bn29,Bs30,Bn31,Bs32,Bs36",
            "10:Bs2,R3,Bw4,R5-9,Bw10,R11-24,Bw25-27,R28-32,Bw33-35,Bs36",
            "11:Bs2,Bn3,Bn5,Bs6,Bn7,Bs8,Bn9,Bn11,Bs12,Bn13-15,Bs16,Bn17-19,Bs20,Bn21,Bs22,Bn23,Bs24,Be27,R28-32,Be33-34,R35-36,Be37-38,Bs39",
            "12:Bs2,Bn3,Bn5,Bs6,Bn7,Bs8,Bn9,Bn11,Bs12,Bn13-15,Bs16,Bn17-19,Bs20,Bn21,Bs22,Bn23,Bs24,Bn27,Bs28,Bn29,Bs30,Bn31,Bs32,Bn35,Bs36,Bs39",
            "13:Bs2,Bn3,Tn5,Bs6,Gn7,Bs8,Bn9,1n10,Bn11,Bs12,Bn13,1n14,Bn15,Bs16,Bn17,1n18,Bn19,Bs20,Cn21,Bs22,Cn23,Bs24,2n26,Bn27,Bs28,An29,Bs30,An31,Bs32,2n34,Bn35,Bs36,Bs39",
            "14:Bs2,Bn3,Bn5,Bw6,Bn7,Bw8,Bn10,Bw11-12,Bn14,Bw15-16,Bn18,Bw19-20,Bn21,Bw22,Bn23,Bw24,Bn26,Bw27-28,Bn29,Bw30,Bn31,Bw32,Bn34,Bw35-36,Bs39",
            "15:Bs2,Bn3,Bs6,Bw7-39",
            "16:Be2,R3,Be4-5,R6,Be7,Bs8,Be13-25,Bs26,Bw27-31",
            "17:Bn3,Be5,R6,Be7,R8,Be9-11,Bs12,R13,Bw14-17,Be24-25,R26,Be27-28,R29,Be30,R31,Be32-35,Bs36",
            "18:Bn3,Bn5,Bs6,Bs8,Be10-11,R12-13,Be14,R15,Be16,R17,Be18-21,Bs22,Bn24,Be25,R26,Be27-28,R29,Be30,R31,Bs32,Bs36",
            "19:Bn3,Bn5,Bs6,Be7,R8,Be9,R10,Be11,R12-13,Bs14,Bn15,Bn17,Be19-21,R22,Be23,R24-26,Be27,Bs28,Bn29,Bn31,Bs32,Bs36",
            "20:Bn3,Bn5,Bs6,Bn7,Bs8,Be9,R10,Be11,R12-15,Bs16,Bn17,Bn19,Bs22,Be23,R24-26,Be27,R28-29,Bs30,Bn31,Bs32,Bs36",
            "21:Bn3,Bn5,Bs6,Bn7,Bs8,Bn9-10,Be11,R12-17,Bs18,Bn19,Bs22,Bn23-25,Bs26,Bs28,Bn29,Bs30,Bn31,Bs32,Bs36",
            "22:Bs1,Bw2,R3,Bw4,R5-19,Bw20-21,R22-26,Bw27,R28-32,Bw33,Bs36",
            "23:Bs1,Bn3,Bn5,Bs6,Bn7,Bs8,Bn9-11,Bs12,Bn13,Bs14,Bn15,Bs16,Bn17,Bs18,Bn19,Bs22,Bn23-25,Bs26,Be27,R28-33,Be34-35,R36,Be37-39,Bs40",
            "24:Bs1,Bn3,Bn5,Bs6,Bn7,Bs8,Bn9-11,Bs12,Bn13,Bs14,Bn15,Bs16,Bn17,Bs18,Bn19,Bs22,Bn23-25,Bs26,Bn27,Bs28,Bn29,Bs30,Bn31,Bs32,Bn33,Bs36,Bs40",
            "25:Bs1,Bn3,An5,Bs6,Tn7,Bs8,Bn9,1n10,Bn11,Bs12,Cn13,Bs14,Cn15,Bs16,An17,Bs18,Bn19,2n20,Bs22,Bn23,1n24,Bn25,Bs26,Gn27,Bs28,Cn29,Bs30,An31,Bs32,Bn33,2n34,Bs36,Bs40",
            "26:Bs1,Bn3,Bn5,Bw6,Bn7,Bw8,Bn10,Bw11-12,Bn13,Bw14,Bn15,Bw16,Bn17,Bw18,Bn20,Bw21-22,Bn24,Bw25-26,Bn27,Bw28,Bn29,Bw30,Bn31,Bw32,Bn34,Bw35-36,Bs40",
            "27:Bs1,Bn3,Be10,Bs11,Bw12-40",
            "28:Bs1,Bn3,Bn10,Bs11,Be14-22,Bs23,Bw24-28",
            "29:Be1-2,R3,Be4-9,R10-11,Be12,Bs13,Bn14,Be21-22,R23,Be24-25,R26,Be27,R28,Be29-32,Bs33",
            "30:Bn3,Be9,R10-11,Be12,R13-14,Be15-18,Bs19,Bn21,Be22,R23,Be24-25,R26,Be27,R28,Bs29,Bs33",
            "31:Bn3,Bn9-10,Bs11,Bs13,Bn14,Be16-18,R19,Be20,R21-23,Be24,Bs25,Bn26,Bn28,Bs29,Bs33",
            "32:Bn3,Be8,R9-11,Be12,R13-14,Bs15,Bn16,Bs19,Be20,R21-23,Be24,R25-26,Bs27,Bn28,Bs29,Bs33",
            "33:Bn3,Bw4-7,R8-11,Bw12,Bs13,Bn14,Bs15,Bn16,Bs19,Bn20-22,Bs23,Be24,R25-29,Be30-32,R33,Be34-38,Bs39",
            "34:Bn8-10,Bs11,Bn12,Bs13,Bn14,Bs15,Bn16,Bs19,Bn20-22,Bs23,Bn24,Bs25,Bn26,Bs27,Bn28,Bs29,Bn30,Bs33,Bs39",
            "35:Bn8,1n9,Bn10,Bs11,Gn12,Bs13,Cn14,Bs15,Bn16,2n17,Bs19,Bn20,1n21,Bn22,Bs23,An24,Bs25,Cn26,Bs27,An28,Bs29,Bn30,2n31,Bs33,Bs39",
            "36:Bn9,Bw10-11,Bn12,Bw13,Bn14,Bw15,Bn17,Bw18-19,Bn21,Bw22-23,Bn24,Bw25,Bn26,Bw27,Bn28,Bw29,Bn31,Bw32-33,Bs39",
            "37:Bs21,Bw22-39"
        ),

        // cl_19_police (49x56, 1750 parts)
        "cl_19_police" to compactSol(
            "1:Bs8,Bw9-24",
            "2:Be7,R8,Be9-11,Bs12,Be21-29,Bs30,Bw31-33,Be35-39,Bs40",
            "3:Bn7,Bs8,Be10-11,R12,Be13-19,Bs20,Bn21,Bn23,Be28-29,R30-31,Be32,R33,Be34,R35,Be36-37,Bs38,Bs40",
            "4:Bn7,Bs8,Bn10,Bs12,Be13-19,R20-21,Bs22,Bn23,Be27,R28,Be29,R30-31,Bs32,Bn33,Bn35,Bs38,Bs40",
            "5:Bn7,Bs8,Bn10,Bs12,Bn13,Be15-19,R20-23,Bs24,Bn27-28,Be29,R30-33,Bs34,Bn35,Bs38,Bs40",
            "6:Bn7,Bs8,Be9,R10,Be11,R12-13,Bs14,Bn15,Be17-19,R20-24,Be25,Bs26,Bn27-29,Bs30,Bn31,Bs32,Bn33,Bs34,Bn35,Bs38,Bs40",
            "7:Bn7,Bs8,Bn9-10,Be11,R12-15,Bs16,Bn17,Bs20,Bn21,Bs22,Bn23,Bs24,Bs26,Bn27-29,Bs30,Bn31,Bs32,Bn33,Bs34,Bn35,Bs38,Bs40",
            "8:Bs5,Bw6,R7-17,Bw18-19,R20-24,Bw25,Bs26,Bn27-29,Bs30,Bn31,Bs32,Bn33,Bs34,Bn35,Bs38,Be39,R40,Be41-43,Bs44",
            "9:Bs5,Bn7,Bs8,Bn9-11,Bs12,Bn13,Bs14,Bn15,Bs16,Bn17,Bs20,Bn21,Bs22,Bn23,Bs24,Bn25,Bs26,Bn27-29,Bs30,Bn31,Bs32,Bn33,Bs34,Bn35,Bs38,Bn39,Bs40,Bs44",
            "10:Bs5,Gn7,Bs8,Bn9,1n10,Bn11,Bs12,Tn13,Bs14,Tn15,Bs16,Bn17,2n18,Bs20,Cn21,Bs22,An23,Bs24,Tn25,Bs26,Bn27,1n28,Bn29,Bs30,Cn31,Bs32,An33,Bs34,Bn35,2n36,Bs38,Tn39,Bs40,Bs44",
            "11:Bs5,Bn7,Bw8,Bn10,Bw11-12,Bn13,Bw14,Bn15,Bw16,Bn18,Bw19-20,Bn21,Bw22,Bn23,Bw24,Bn25,Bw26,Bn28,Bw29-30,Bn31,Bw32,Bn33,Bw34,Bn36,Bw37-38,Bn39,Bw40,Bs44",
            "12:Bs5,Bs8,Bw9-44",
            "13:Be4,R5,Be6-7,R8,Be9-11,Bs12,Bw13-15,Be22-31,Bs32",
            "14:Bn4,Bs5,Bn7,Bs8,Be10-11,R12-13,Be14,R15,Be16-19,Bs20,Bn22,Be25-31,R32,Be33,Bs34",
            "15:Bn4,Bs5,Bn7,Bs8,Be9,R10,Be11,R12-13,Bs14,Bn15,Be19,R20,Be21,R22,Be23,Bs24,Bn25,Bn27,Bs32,Be33,R34,Be35-39,Bs40",
            "16:Bn4,Bs5,Bn7,Bs8,Bn9-10,Be11,R12-15,Bs16,Bn19,Bs20,Be21,R22,Be23,R24-25,Bs26,Bn27,Be31,R32-34,Be35,Bs36,Bs40",
            "17:Bn4,Bs5,Bn7,Bs8,Bn9-11,Bs12,Bn13,Bs14,Bn15,Bs16,Bn19,Bs20,Bn21-22,Be23,R24-27,Bs28,Bn31,Bs32,Bn33,Bs34,Bs36,Bs40",
            "18:Bs2,Bw3,R4-5,Bw6,R7-16,Bw17-18,R19-28,Bw29-30,R31-34,Bw35,R36,Bw37-38,Bs40",
            "19:Bs2-3,R4-5,Bw6,R7-16,Bw17-18,R19-28,Bw29-30,R31-34,Bw35,Bs36,Be37,R38,Be39,R40,Be41-44,Bs45",
            "20:Bs2-3,Bn4,Bs5,Bn7,Bs8,Bn9-11,Bs12,Bn13,Bs14,Bn15,Bs16,Bn19,Bs20,Bn21-23,Bs24,Bn25,Bs26,Bn27,Bs28,Bn31,Bs32,Bn33,Bs34,Bn35,Bs36,Bn37-38,Be39,R40,Be41-42,Bs43,Bs45",
            "21:Bs2-3,Bn4,Bs5,Bn7,Bs8,Bn9-11,Bs12,Bn13,Bs14,Bn15,Bs16,Bn19,Bs20,Bn21-23,Bs24,Bn25,Bs26,Bn27,Bs28,Bn31,Bs32,Bn33,Bs34,Bn35,Bs36,Bn37-39,Bs40,Bs43,Bs45",
            "22:Bs2-3,Bn4,Bs5,Gn7,Bs8,Bn9,1n10,Bn11,Bs12,Cn13,Bs14,An15,Bs16,2n18,Bn19,Bs20,Bn21,1n22,Bn23,Bs24,Cn25,Bs26,An27,Bs28,2n30,Bn31,Bs32,Tn33,Bs34,Tn35,Bs36,Bn37,1n38,Bn39,Bs40,Bs43,Bs45",
            "23:Bs2-3,Bn4,Bs5,Bn7,Bw8,Bn10,Bw11-12,Bn13,Bw14,Bn15,Bw16,Bn18,Bw19-20,Bn22,Bw23-24,Bn25,Bw26,Bn27,Bw28,Bn30,Bw31-32,Bn33,Bw34,Bn35,Bw36,Bn38,Bw39-40,Bs43,Bs45",
            "24:Bs2-3,Bn4,Bs5,Bs14,Bw15-42,R43,Bw44-45",
            "25:Bs2-3,Bn4,Bs5,Be12-13,R14,Be15-30,R31,Be32-37,Bs38,Bn39,Bs43",
            "26:Bs2-3,Bn4,Bs5,Bn12,Bs14,Bs18,Bw19-30,R31,Bw32-37,R38-39,Bw40-43",
            "27:Bs2-3,Bn4,Bs5,Bn12,Bs14,Be15-17,R18,Be19-30,R31,Be32,R33,Be34-37,R38-39,Bs40,Bn43",
            "28:Bs2,Be3,R4-5,Be6-9,Bs10,Bw11,R12,Bw13,R14-15,Bw16-17,R18,Bw19-25,Bn31,Bn33,Bs38,Bn39,Bs40,Bn43",
            "29:Bs2,Bn4,Bs5,Be8-9,R10,Be11,R12,Be13,R14-15,Be16-17,R18,Be19-22,R23,Be24,R25,Be26-29,Bs30,Bn31,Bn33,Bs38,Bn39,Bs40,Bn43",
            "30:Bs2,Bn4,Bs5,Bn8,Bs10,Be11,R12,Be13,R14-15,Be16-17,R18,Be19-22,R23,Be24,R25,Be26-29,R30-31,Bs32,Bn33,Bs38,Bn39,Bs40,Bn43",
            "31:Bs2,Bn4,Bs5,Bn8,Bs10,Bn11-12,Be13,R14-15,Be16-17,R18,Be19-22,R23,Be24,R25,Be26-29,R30-33,Bs34,Bs38,Bn39,Bs40,Bn43",
            "32:Be2-3,R4-5,Be6-7,R8,Be9,R10-15,Be16-17,R18,Be19-21,Bs22,Bn23,Bn25,Bs30,Bn31,Bs32,Bn33,Bs34,Bs38,Bn39,Bs40,Bn43",
            "33:Bn4,Bs5,Be7,R8,Be9,R10-15,Be16-17,R18,Be19-21,R22-23,Bs24,Bn25,Bs30,Bn31,Bs32,Bn33,Bs34,Bs38,Bn39,Bs40,Bn43",
            "34:Bn4,Bs5,Bn7-8,Be9,R10-15,Be16-17,R18,Be19-21,R22-25,Bs26,Bs30,Bn31,Bs32,Bn33,Bs34,Bs38,Bn39,Bs40,Bn43",
            "35:Bn4,Bs5,Bn7-9,Bs10,Bn11-13,Bs14,Bn15,Be16-17,R18,Be19-21,R22-26,Be27-29,R30-34,Be35-37,R38-40,Be41-42,R43,Be44-45,Bs46",
            "36:Bn4,Bs5,Bn7-9,Bs10,Bn11-13,Bs14,Bn15-16,Be17,R18,Be19-21,R22-26,Be27-29,R30-34,Be35-37,R38-40,Be41-42,R43,Bs44,Bs46",
            "37:Bn4,Bs5,Bw6,R7-18,Bw19-21,R22-26,Bw27,Bs30,Bn31,Bs32,Bn33,Bs34,Be37,R38-40,Be41-42,R43-44,Be45,R46,Bs47",
            "38:Bs1,Bw2-3,R4-5,Bw6,R7-18,Bw19-21,Bs22,Bn23,Bs24,Bn25,Bs26,Bn27,Bs30,Bn31,Bs32,Bn33,Bs34,Bn37,Bs38,Bn39,Bs40,Bn43,Bs44,Bs46-47",
            "39:Bs1,Bn4,Bs5,Bn7-9,Bs10,Bn11-13,Bs14,Bn15-17,Bs18,Bn21,Bs22,Bn23,Bs24,Bn25,Bs26,Bn27,Bs30,Bn31,Bs32,Bn33,Bs34,Bn37,Bs38,Bn39,Bs40,Bn43,Bs44,Bs46-47",
            "40:Bs1,Bn4,Bs5,Bn7,1n8,Bn9,Bs10,Bn11,1n12,Bn13,Bs14,Bn15,1n16,Bn17,Bs18,2n20,Bn21,Bs22,Cn23,Bs24,An25,Bs26,Bn27,2n28,Bs30,Cn31,Bs32,Cn33,Bs34,2n36,Bn37,Bs38,An39,Bs40,Bn43,Bs44,Bs46-47",
            "41:Bs1,Bn4,Bs5,Bn8,Bw9-10,Bn12,Bw13-14,Bn16,Bw17-18,Bn20,Bw21-22,Bn23,Bw24,Bn25,Bw26,Bn28,Bw29-30,Bn31,Bw32,Bn33,Bw34,Bn36,Bw37-38,Bn39,Bw40,Bn43,Bs44,Bs46-47",
            "42:Bs1,Bn4,Bs5,Bs9,Bw10-42,R43,Bw44,Bs46-47",
            "43:Bs1,Bn4,Bs5,Bs9,Bs13,Bw14-42,R43,Bw44-46,Bs47",
            "44:Be1-3,R4-5,Be6-8,R9,Be10-12,R13,Be14-16,Bs17,Bs19,Bw20-42,R43,Bw44-47",
            "45:Bn4,Bs5,Bs9,Bs13,Bn14,Bs17,Bs19,Be22-28,Bs29,Bw30-32,Be34-38,Bs39,Bn43",
            "46:Bn4,Bs5,Bs9,Be12,R13-14,Be15-16,R17,Be18,R19,Be20,Bs21,Bn22,Bn24,Be27-28,R29-30,Be31,R32,Be33,R34,Be35-36,Bs37,Bs39,Bn43",
            "47:Bn4,Bs5,Bs9,Bn12,Bs13,Bn14,Bs17,Be18,R19,Be20,R21-22,Bs23,Bn24,Be26,R27,Be28,R29-30,Bs31,Bn32,Bn34,Bs37,Bs39,Bn43",
            "48:Bn4,Bs5,Bs9,Bn12,Bs13,Bn14,Bs17,Bn18,Bs19,Be20,R21-24,Bs25,Bn26-27,Be28,R29-32,Bs33,Bn34,Bs37,Bs39,Bn43",
            "49:Bn4,Bs5,Be8,R9,Be10-11,R12-14,Be15-16,R17-34,Be35-36,R37,Be38,R39,Be40-42,Bn43",
            "50:Bn4,R5,Bw6-7,R8-9,Bw10-11,R12-14,Bw15-16,R17-34,Bw35-36,R37,Bw38,Bs39",
            "51:Bs5,Bn8,Bs9,Bn12,Bs13,Bn14,Bs17,Bn18,Bs19,Bn20,Bs21,Bn22,Bs23,Bn24,Bs25,Bn26-28,Bs29,Bn30,Bs31,Bn32,Bs33,Bn34,Bs37,Bn38,Bs39",
            "52:Bs5,An8,Bs9,2n11,Bn12,Bs13,Bn14,2n15,Bs17,Tn18,Bs19,Tn20,Bs21,Cn22,Bs23,An24,Bs25,Bn26,1n27,Bn28,Bs29,Cn30,Bs31,An32,Bs33,Bn34,2n35,Bs37,Gn38,Bs39",
            "53:Bs5,Bn8,Bw9,Bn11,Bw12-13,Bn15,Bw16-17,Bn18,Bw19,Bn20,Bw21,Bn22,Bw23,Bn24,Bw25,Bn27,Bw28-29,Bn30,Bw31,Bn32,Bw33,Bn35,Bw36-37,Bn38,Bw39",
            "54:Be5-23,Bs24"
        ),

        // cl_22_politicians (41x39, 953 parts)
        "cl_22_politicians" to compactSol(
            "1:Bs9,Bw10-35",
            "2:Be5-8,R9,Be10-30,Bs31,Bn35",
            "3:Be2-4,R5,Be6-8,R9,Be10-15,R16,Be17-18,Bs19,Bw20-26,Bs31,Bn35",
            "4:Bn2,Bn5,Bs9,Be10-11,R12,Be13-14,Bs15,R16,Bw17-18,R19,Bw20-24,Bn26,Bs31,Bn35",
            "5:Bn2,Bn5,Bs9,Bn10,Bn12,Be14,R15-16,Be17-18,R19,Be20-23,R24,Be25,R26,Bs27,Bs31,Bn35",
            "6:Bn2,Bn5,Bs9,Bn10,Be11,R12,Be13,R14-16,Be17-18,R19,Be20-22,Bs23,Bn24,Bn26,Bs27,Bs31,Bn35",
            "7:Bn2,Bn5,Be8,R9-12,Bs13,Bn14,Bs15,Bn16,Bs19,Bs23,Bn24,Bn26,Bs27,Bs31,Bn35",
            "8:Bn2,Bs3,Bw4,R5,Bw6-7,R8-16,Bw17-18,R19,Bw20-22,R23-24,Bw25,R26-27,Bw28-30,Bs31,Bn35",
            "9:Bn2,Bs3,Bn5,Bn8,Bs9,Bn10-12,Bs13,Bn14,Bs15,Bn16,Be17-18,R19,Be20-22,R23-24,Be25,R26-27,Be28-29,R30-31,Be32-34,R35,Bs36",
            "10:Bn2,Bs3,Bn5,Bs6,Bw7,R8-17,Bw18,R19,Bw20,Bs23,Bn24,Bn26,Bs27,Be29,R30-31,Be32-34,R35-36,Bs37",
            "11:Bn2,Bs3-4,R5-6,Bw7,R8-17,Bw18,Bs19,Bn20,Bs23,Bn24,Bn26,Bs27,Be28,R29-31,Be32-33,Bs34,Bn35,Bs36-37",
            "12:Bn2,Bs3-4,Bn5,Bs6,Bn8,Bs9,Bn10-12,Bs13,Bn14,Bs15,Bn16-18,Bs19,Bn20,Bs23,Bn24,Bn26,Bs27,Bn28-30,Bs31,Bs34,Bn35,Bs36-37",
            "13:Bn2,Bs3-4,Bn5,Bs6,Gn8,Bs9,Bn10,1n11,Bn12,Bs13,Cn14,Bs15,Bn16,1n17,Bn18,Bs19,Bn20,2n21,Bs23,Bn24,1n25,Bn26,Bs27,Bn28,1n29,Bn30,Bs31,Bs34,Bn35,Bs36-37",
            "14:Bn2,Bs3-4,Bn5,Bs6,Bn8,Bw9,Bn11,Bw12-13,Bn14,Bw15,Bn17,Bw18-19,Bn21,Bw22-23,Bn25,Bw26-27,Bn29,Bw30-31,Bs34,Bn35,Bs36-37",
            "15:Bn2,Bs3,Be4,R5-6,Be7-9,Bs10,Bs14,Bw15-33,R34-35,Bw36,Bs37",
            "16:Bn2,Be3-4,R5-6,Be7-9,R10,Be11-13,R14,Be15-19,Bs20,Bs24,Bw25-33,R34-35,Bw36-37",
            "17:Bn2,Bn5,Bs6,Bs10,Bs14,Bs18,Bw19,R20,Bw21-23,R24,Bw25-34,Bn35",
            "18:Bn2,Bn5,Bs6,Bs10,Be11-13,R14,Be15-17,R18,Be19,R20,Be21-23,R24,Be25,Bs26,Bn27,Bn29,Bn34-35",
            "19:Bn2,Bn5,Bs6,Bs10,Bn11,Bs14,Be15-17,R18,Be19,R20,Be21-23,R24,Be25,R26-27,Bs28,Bn29,Bn34-35",
            "20:Bn2,Bn5,Bs6,Bs10,Bn11,Bs14,Bn15,Be17,R18,Be19,R20,Be21-23,R24,Be25,R26-29,Bs30,Bn34-35",
            "21:Bn2,Bw3-4,R5-6,Bw7-9,Bs10,Bn11,Bs14,Bn15,Be16,R17-18,Be19,R20,Be21-23,R24,Be25,R26-30,Be31-33,R34-35,Be36-37,Bs38",
            "22:Bs1,Bw2-4,R5-6,Bw7-8,R9-11,Bw12-13,R14-18,Bw19,R20,Bw21,Bs24,Be25,R26-30,Be31-33,R34-35,Be36-37,R38,Bs39",
            "23:Bs1,Bn5,R6,Bw7-8,R9-11,Bw12-13,R14-18,Bw19,Bs20,Bn21,Bs24,Bn25,Bs26,Bn27,Bs28,Bn29,Bs30,Bn34-35,Bs38-39",
            "24:Bs1,Bn5,Bs6,Bn9,Bs10,Bn11,Bs14,Bn15-17,Bs18,Bn19,Bs20,Bn21,Bs24,Bn25,Bs26,Bn27,Bs28,Bn29,Bs30,Bn34-35,Bs38-39",
            "25:Bs1,Bn5,Bs6,An9,Bs10,Bn11,2n12,Bs14,Bn15,1n16,Bn17,Bs18,An19,Bs20,Bn21,2n22,Bs24,Gn25,Bs26,Cn27,Bs28,An29,Bs30,Bn34-35,Bs38-39",
            "26:Bs1,Bn5,Bs6,Bn9,Bw10,Bn12,Bw13-14,Bn16,Bw17-18,Bn19,Bw20,Bn22,Bw23-24,Bn25,Bw26,Bn27,Bw28,Bn29,Bw30,Bn34-35,Bs38-39",
            "27:Bs1,Bn5,Bs6,Bs14,Bw15-33,R34-35,Bw36-38,Bs39",
            "28:Be1-4,R5-6,Be7-13,R14,Be15,Bs16,Bs20,Bw21-33,R34-35,Bw36-39",
            "29:Bn5,Bs6,Bs14,Be15,R16,Be17-19,R20,Be21-23,Bs24,R25,Bw26-27,Bn34-35",
            "30:Bn5,Bs6,Bs14,Bn15,Bs16,Be19,R20,Be21-23,R24-25,Bs26,Bn27,Bn34-35",
            "31:Bn5,Bs6,Bs14,Bn15,Bs16,Bn19,Bs20,Be23,R24-27,Bs28,Bn34-35",
            "32:Bn5,Bs6,Be11-13,R14-16,Be17-18,R19-20,Be21-22,R23-28,Be29-33,R34,Bn35",
            "33:Bn5,R6,Bw7-10,R11,Bw12-13,R14-16,Bw17,Bn19,Bs20,Be21-22,R23-28,Be29-33,Bn34",
            "34:Bs6,Bn11,Bs14,Bn15,Bs16,Bn17,Bn19,Bs20,Bn21,Bn23,Bs24,Bn25,Bs26,Bn27,Bs28",
            "35:Bs6,Bn11,2n12,Bs14,Gn15,Bs16,Bn17,1n18,Bn19,Bs20,Bn21,1n22,Bn23,Bs24,An25,Bs26,An27,Bs28",
            "36:Bs6,Bn12,Bw13-14,Bn15,Bw16,Bn18,Bw19-20,Bn22,Bw23-24,Bn25,Bw26,Bn27,Bw28",
            "37:Be6-19,Bs20"
        ),

        // cl_23_academics (47x45, 1300 parts)
        "cl_23_academics" to compactSol(
            "1:Bs10,Bw11-23",
            "2:Bs10,Be13-19,Bs20,Bw21-42",
            "3:Bs10,Be11-12,R13,Be14-15,Bs16,Bw17-19,R20,Bw21-28,R29,Bw30-39,Bn42",
            "4:Be3-9,R10-11,Be12,R13,Be14-15,R16,Be17-19,R20,Be21-23,Bs24,Bw25-28,R29,Bw30-31,Bn39,Bn42",
            "5:Bn3,Be9,R10-11,Bs12,Bn13,Bn15,Bs16,Be18-19,R20,Be21-23,R24,Be25-28,R29,Be30,R31,Be32-35,Bs36,Bn39,Bn42",
            "6:Bn3,Bn9,Bs10,Bn11,Bs12,Bn13,Be14,R15-16,Be17,R18,Be19,R20,Be21-23,R24,Be25-27,Bs28,Bn29,Bn31,Bs36,Bn39,Bn42",
            "7:Bn3,Bn9,Bs10,Bn11,Bs12,Bn13-15,Bs16,Be17,R18,Be19,R20,Be21-23,R24,Be25-27,R28-29,Bs30,Bn31,Bs36,Bn39,Bn42",
            "8:Bn3,Bn9,Bs10,Bn11,Bs12,Bn13-15,Bs16,Bn17-18,Be19,R20,Be21-23,R24,Be25-27,R28-31,Bs32,Bs36,Bn39,Bn42",
            "9:Bn3,Bs4,Bw5-8,R9-20,Bw21-23,R24,Bw25-27,R28-32,Bw33-35,Bs36,Bn39,Bn42",
            "10:Bn3,Bs4,Bs6,Bw7-8,R9-20,Bw21,Be23,R24,Be25-27,R28-32,Be33-34,R35-36,Be37-38,R39,Bs40,Bn42",
            "11:Bn3,Bs4-5,R6,Bw7-8,R9-21,Bw22,Bn23,Bs24,Be27,R28-32,Be33-34,R35-36,Be37-38,R39-40,Bs41,Bn42",
            "12:Bn3,Bs4-6,Bn9,Bs10,Bn11,Bs12,Bn13-15,Bs16,Bn17-19,Bs20,Bn21-23,Bs24,Bn27,Bs28,Bn29,Bs30,Bn31,Bs32,Bn35,Bs36,Bn39,Bs40-41,Bn42",
            "13:Bn3,Bs4-6,Tn9,Bs10,Gn11,Bs12,Bn13,1n14,Bn15,Bs16,Bn17,1n18,Bn19,Bs20,Bn21,1n22,Bn23,Bs24,2n26,Bn27,Bs28,Cn29,Bs30,Cn31,Bs32,2n34,Bn35,Bs36,Bn39,Bs40-41,Bn42",
            "14:Bn3,Bs4-6,Bn9,Bw10,Bn11,Bw12,Bn14,Bw15-16,Bn18,Bw19-20,Bn22,Bw23-24,Bn26,Bw27-28,Bn29,Bw30,Bn31,Bw32,Bn34,Bw35-36,Bn39,Bs40-41,Bn42",
            "15:Bn3,Bs4-5,Be6-9,Bs10,Bs12,Bw13-38,R39,Bw40,Bs41,Bn42",
            "16:Bn3,Bs4,Be5-9,R10,Be11,R12,Be13-15,Bs16,Be21-35,Bs36,Bw37-38,R39,Bw40,R41-42,Bw43-45",
            "17:Bn3,Bs4,Bs10,Bs12,Bs16,Bs20,R21,Bw22-35,R36,Bw37-38,R39,Bw40-41,Bn42,Bn45",
            "18:Bn3,Be4-9,R10,Be11,R12,Be13-15,R16,Be17-19,R20-21,Bs22,Bn25,Bn27,Bs36,Bn39,Bn42,Bn45",
            "19:Bn3,Bs10,Bs12,Bs16,Be18-19,R20-22,Be23-24,R25,Be26,R27,Be28-31,Bs32,Bs36,Bn39,Bn42,Bn45",
            "20:Bn3,Bs10,Bs12,Be15,R16,Be17,R18,Be19,R20-22,Be23,Bs24,Bn25,Bn27,Bs32,Bs36,Bn39,Bn42,Bn45",
            "21:Bn3,Bs10,Bs12,Bn15,Bs16,Be17,R18,Be19,R20-22,Be23,R24-25,Bs26,Bn27,Bs32,Bs36,Bn39,Bn42,Bn45",
            "22:Bn3,Bs10,Bs12,Bn15,Bs16,Bn17-18,Be19,R20-22,Be23,R24-27,Bs28,Bs32,Bs36,Bn39,Bn42,Bn45",
            "23:Bn3,Be9,R10,Be11,R12,Be13-14,R15-22,Be23,R24-28,Be29-31,R32,Be33-35,R36,Be37-38,R39,Be40-41,Bn42,Bn45",
            "24:Bs1,Bw2,R3,Bw4-8,R9-10,Bw11,R12,Bw13-14,R15-22,Bw23,R24-28,Bw29-31,R32,Bw33-34,Bs36,Bn39,Bn45",
            "25:Bs1-2,R3,Bw4-8,R9-10,Bw11,R12,Bw13-14,R15-22,Bw23,R24-28,Bw29-31,R32,Bw33,Bn34,Be35,R36,Be37-38,R39,Be40-43,Bs44,Bn45",
            "26:Bs1-2,Bn3,Bs7,Bw8,R9-10,Bw11,R12,Bw13-14,R15-22,Bw23,R24-28,Bw29,Bs32,Bn33-35,Bs36,Bn39,Bs44,Bn45",
            "27:Bs1-2,Bn3,Bw4-6,R7,Bw8,R9-10,Bw11,Bs12,Bn15,Bs16,Bn17-19,Bs20,Bn21,Bs22,Be23,R24-29,Be30-31,R32-36,Be37-38,R39,Be40-42,Bs43-44,Bn45",
            "28:Bs1-2,Bs7,Bn9,Bs10,Bn11,Bs12,Bn15,Bs16,Bn17-19,Bs20,Bn21,Bs22,Bn23,Bs24,Bn25,Bs26,Bn27,Bs28,Bn29,Bs32,Bn33-35,Bs36,Bn39,Bs43-44,Bn45",
            "29:Bs1-2,Bs7,An9,Bs10,An11,Bs12,2n14,Bn15,Bs16,Bn17,1n18,Bn19,Bs20,Tn21,Bs22,Tn23,Bs24,Cn25,Bs26,An27,Bs28,Bn29,2n30,Bs32,Bn33,1n34,Bn35,Bs36,Bn39,Bs43-44,Bn45",
            "30:Bs1-2,Bs7,Bn9,Bw10,Bn11,Bw12,Bn14,Bw15-16,Bn18,Bw19-20,Bn21,Bw22,Bn23,Bw24,Bn25,Bw26,Bn27,Bw28,Bn30,Bw31-32,Bn34,Bw35-36,Bn39,Bs43-44,Bn45",
            "31:Bs1-2,Bs7,Bs13,Bw14-38,R39,Bw40-43,Bs44,Bn45",
            "32:Bs1,Be2-6,R7,Be8-12,R13,Be14,Bs15,Bs17,Bw18-21,R22,Bw23,R24,Bw25-38,R39,Bw40-44,Bn45",
            "33:Be1-6,R7,Be8-12,R13,Be14,R15,Be16,R17,Be18-20,Bs21,Bn22,Bn24,Be26-32,Bs33,Bn39,Bn45",
            "34:Bs7,Be11-12,R13,Be14,R15,Be16,R17,Be18-20,R21-22,Be23,R24,Be25,R26,Be27-28,Bs29,Bs33,Bn39,Bn45",
            "35:Bs7,Be10,R11,Be12,R13,Be14,R15,Be16,R17,Be18-20,R21-22,Bs23,Bn24,Bn26,Bs29,Be30-32,R33,Be34,Bs35,Bn39,Bn45",
            "36:Bs7,Bn10-11,Be12,R13,Be14,R15,Be16,R17,Be18-20,R21-24,Bs25,Bn26,Bs29,Bn30,Bn32,Bs33,Bs35,Bn39,Bn45",
            "37:Bs7,Bn10-12,Bs13,Bs15,Bs17,Be18-20,R21-26,Be27-28,R29-30,Bs31,Bn32,Bs33,Bs35,Bn39,Bn45",
            "38:Bs7,Bn10-12,Bs13,Be14,R15,Be16,R17-18,Be19-20,R21-26,Be27-28,R29-33,Be34,R35,Be36-38,R39,Be40-44,Bn45",
            "39:Bs7,Bn10-12,Bs13,Bn14,Bs15,Bn16,Bs17,Bn18,Bs21,Bn22,Bs23,Bn24,Bs25,Bn26,Bs29,Bn30,Bs31,Bn32,Bs33,Be34,R35,Be36-38,Bn39",
            "40:Bs7,Bn10-12,Bs13,Bn14,Bs15,Bn16,Bs17,Bn18,Bs21,Bn22,Bs23,Bn24,Bs25,Bn26,Bs29,Bn30,Bs31,Bn32,Bs33,Bn34,Bs35",
            "41:Bs7,Bn10,1n11,Bn12,Bs13,Cn14,Bs15,An16,Bs17,Bn18,2n19,Bs21,Cn22,Bs23,An24,Bs25,Bn26,2n27,Bs29,Cn30,Bs31,An32,Bs33,Gn34,Bs35",
            "42:Bs7,Bn11,Bw12-13,Bn14,Bw15,Bn16,Bw17,Bn19,Bw20-21,Bn22,Bw23,Bn24,Bw25,Bn27,Bw28-29,Bn30,Bw31,Bn32,Bw33,Bn34,Bw35",
            "43:Be7-22,Bs23"
        ),

        // cl_24_engineers (47x46, 1319 parts)
        "cl_24_engineers" to compactSol(
            "1:Bs13,Bw14-23",
            "2:Bs13,Be18-32,Bs33,Bw34-39",
            "3:Bs13,Be15-17,R18,Be19-28,Bs29,Bs33,Bn39",
            "4:Be6-12,R13,Be14,R15,Be16,Bs17,Bn18,Bs29,Bs33,Bn39",
            "5:Bn6,Bn12,Bs13,Bn15,Be16,R17-18,Be19-24,Bs25,Bs29,Bs33,Bn39",
            "6:Bn6,Bn12,Bs13,Be14,R15-18,Be19-20,Bs21,Bs25,Bs29,Bs33,Bn39",
            "7:Bs4,Bw5,R6,Bw7-11,R12-18,Bw19-20,R21,Bw22-24,R25,Bw26-28,R29,Bw30-32,Bs33,Bn39",
            "8:Bs4,Bn6,Bs7,Bw8-11,R12-18,Bw19-20,R21,Bw22-24,R25,Bw26-28,R29,Bw30-31,Bn32,Bs33,Bn39",
            "9:Bs4,Bn6,Bs7,Bn12,Bs13,Bn14-16,Bs17,Bn18,Be19-20,R21,Be22-24,R25,Be26-28,R29,Be30,R31-33,Be34-38,R39,Bs40",
            "10:Bs4-5,R6-7,Bw8-11,R12-19,Bw20,R21,Bw22-23,Bs25,Bs29,Be30,R31-33,Be34-38,R39-40,Bs41",
            "11:Bs4-5,Bn6,Bs7,Bs9,Bw10-11,R12-19,Bw20,R21,Bw22,R23,Bw24,R25,Bw26,Bs29,Bn30-32,Bs33,Bn39,Bs40-41",
            "12:Bs4-5,Bn6,Bs7,Bs9,Bn12,Bs13,Bn14-16,Bs17,Bn18-19,Be20,R21,Be22,R23,Be24,R25-26,Be27-28,R29-33,Be34-36,Bs37,Bn39,Bs40-41",
            "13:Bs4-5,Bn6,Bs7-8,R9,Bw10-11,R12-21,Bw22,Bn23,Be24,R25-26,Be27-28,R29-33,Be34-36,R37,Bs38,Bn39,Bs40-41",
            "14:Bs4-5,Bn6,Bs7-9,Bn12,Bs13,Bn14-16,Bs17,Bn18-20,Bs21,Bn22-24,Bs25,Bn26,Bs29,Bn30-32,Bs33,Bs37-38,Bn39,Bs40-41",
            "15:Bs4-5,Bn6,Bs7-9,Gn12,Bs13,Bn14,1n15,Bn16,Bs17,Bn18,1n19,Bn20,Bs21,Bn22,1n23,Bn24,Bs25,Bn26,2n27,Bs29,Bn30,1n31,Bn32,Bs33,Bs37-38,Bn39,Bs40-41",
            "16:Bs4-5,Bn6,Bs7-9,Bn12,Bw13,Bn15,Bw16-17,Bn19,Bw20-21,Bn23,Bw24-25,Bn27,Bw28-29,Bn31,Bw32-33,Bs37-38,Bn39,Bs40-41",
            "17:Be4,R5-9,Be10-33,Bs34,Bs37-38,Bn39,Bs40-41",
            "18:Be5,R6-9,Be10-29,Bs30,Bs32,Bw33,R34,Bw35-36,R37-40,Bw41",
            "19:Bn6,Bs7-9,Bs14,Bw15-29,R30,Bw31,R32,Bw33,R34,Bw35-37,Bs38,Bn39,Bs40",
            "20:Bn6,Bs7-9,Bs14,Bs18,Bw19-29,R30,Bw31,R32-34,Bw35-36,R37-39,Bw40",
            "21:Bn6,Bs7,Be8,R9,Be10-13,R14,Be15-17,R18,Be19-21,Bs22,Bs26,Bw27-29,R30,Bw31,R32-34,Bw35-36,R37,Bw38,Bn39",
            "22:Bn6,Bs7,Bn8,Bs9,Be11-13,R14,Be15-17,R18,Be19-21,R22,Be23-25,R26,Be27-29,R30,Be31,R32-34,Be35-36,R37-39,Be40-41,Bs42",
            "23:Bs1,Bw2-5,R6-9,Bw10,R11,Bw12-13,R14,Bw15-17,R18,Bw19-21,R22,Bw23-25,Bs26,Bs30,Be31,R32-34,Be35-36,R37-38,Bn39,Bs42",
            "24:Bs1,Bs3,Bw4-5,R6-9,Bw10,R11,Bw12-13,Bs14,Bs18,Be19-21,R22,Be23-24,R25-26,Be27-29,R30-34,Be35-36,R37-39,Be40-41,R42,Bs43",
            "25:Bs1-2,R3,Bw4-5,R6-9,Bw10,R11,Bw12,R13-14,Bw15-17,R18-19,Bw20-21,Bs22,Be23-24,R25-26,Be27-29,R30-34,Be35-36,R37-39,Be40-41,R42-43,Bs44",
            "26:Bs1-3,Bn6,Bs7,Bn8,Bs9,Bn11,Bn13,Bs14,Bs18,Bn19,Bn21,Bs22,Bn23,Be24,R25-26,Be27-29,R30-34,Be35-36,R37-39,Be40-41,R42-44,Bs45",
            "27:Bs1-3,Bn6,Bs7,Bn8,Bs9,Bw10,R11,Bw12,R13-14,Bw15-17,R18-19,Bw20,R21-26,Bw27,Bs30,Bn31,Bs32,Bn33,Bs34,Bn37-39,Bs42-45",
            "28:Bs1-3,Bn6,Bs7,Bn8,Bs9,Bn11,Bn13,Bs14,Bn15,Bs18,Bn19,Bn21,Bs22,Bn23-25,Bs26,Bn27,Bs30,Bn31,Bs32,Bn33,Bs34,Bn37-39,Bs42-45",
            "29:Bs1-3,Bn6,Bs7,Bn8,Bs9,Bn11,1n12,Bn13,Bs14,Bn15,2n16,Bs18,Bn19,1n20,Bn21,Bs22,Bn23,1n24,Bn25,Bs26,Bn27,2n28,Bs30,Cn31,Bs32,Cn33,Bs34,Bn37-39,Bs42-45",
            "30:Bs1-3,Bn6,Bs7,Bn8,Bs9,Bn12,Bw13-14,Bn16,Bw17-18,Bn20,Bw21-22,Bn24,Bw25-26,Bn28,Bw29-30,Bn31,Bw32,Bn33,Bw34,Bn37-39,Bs42-45",
            "31:Be1,R2-3,Be4-5,R6-9,Be10-26,Bs27,Bs31,Bw32-36,R37-39,Bw40-41,R42-44,Bw45",
            "32:Bs2-3,Bn6,Be7,R8-9,Be10-14,Bs15,Bs17,Bw18-26,R27,Bw28-30,R31,Bw32-36,R37-39,Bw40-42,Bs43-44",
            "33:Bs2,Be3-5,R6,Be7,R8-9,Be10-14,R15,Be16,R17,Be18,Bs19,Bs21,Bw22-26,R27,Bw28-30,R31,Bw32-36,R37-39,Bw40-43,Bs44",
            "34:Be2-5,R6,Be7,R8-9,Be10-14,R15,Be16,R17,Be18,R19,Be20,R21,Be22,Bs23,Bs25,Bw26,R27,Bw28-30,R31,Bw32-36,R37-39,Bw40-44",
            "35:Bn6,Bn8,Bs9,Be12-14,R15,Be16,R17,Be18,R19,Be20,R21,Be22,R23,Be24,R25,Be26,R27,Be28-30,R31,Be32,Bs33,Bn37-39",
            "36:Bn6,Bw7,R8-9,Bw10-11,R12,Bw13-14,R15,Bw16,R17,Bw18,R19,Bw20,R21,Bw22,R23,Bw24,R25,Bw26,R27-28,Bw29-30,R31,Bw32,Bs33,Bn37-39",
            "37:Bn8,Bs9,Bn12,Bs15,Be16,R17,Be18,R19,Be20,R21,Be22,R23,Be24,R25,Be26,R27-28,Be29-30,R31-33,Be34-36,R37-38,Bn39",
            "38:Bn8,Bs9,Bn12,Bs15,Bn16,Bs17,Be18,R19,Be20,R21,Be22,R23,Be24,R25,Be26,R27-28,Be29-30,R31-33,Be34-36,Bn37-38",
            "39:Bn8,Bs9,Bn12,Bs15,Bn16,Bs17,Bn18,Bs19,Bs21,Be22,R23,Be24,R25,Be26,R27-28,Be29-30,R31-33,Be34-37,Bn38",
            "40:Bn8,R9,Bw10-11,R12,Bw13-14,R15-19,Bw20,R21-23,Bw24,Bs25,Bn26,Bs27,Bn28,Bs31,Bn32,Bs33",
            "41:Bs9,Bn12,Bs15,Bn16,Bs17,Bn18,Bs19,Bn20,Bs21,Bn22,Bs23,Bn24,Bs25,Bn26,Bs27,Bn28,Bs31,Bn32,Bs33",
            "42:Bs9,Bn12,2n13,Bs15,An16,Bs17,An18,Bs19,Cn20,Bs21,Cn22,Bs23,An24,Bs25,An26,Bs27,Bn28,2n29,Bs31,Gn32,Bs33",
            "43:Bs9,Bn13,Bw14-15,Bn16,Bw17,Bn18,Bw19,Bn20,Bw21,Bn22,Bw23,Bn24,Bw25,Bn26,Bw27,Bn29,Bw30-31,Bn32,Bw33",
            "44:Be9-22,Bs23"
        )
    )
}
