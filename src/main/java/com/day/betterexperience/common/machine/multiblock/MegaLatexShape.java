package com.day.betterexperience.common.machine.multiblock;

final class MegaLatexShape {

    static final int WIDTH = 15;
    static final int HEIGHT = 11;
    static final int DEPTH = 15;

    static final int HORIZONTAL_OFFSET = 7;
    static final int VERTICAL_OFFSET = 9;
    static final int DEPTH_OFFSET = 0;

    // Fixed casings exclude the replaceable H positions.
    static final int CASING_COUNT = 479;
    static final int FRAME_COUNT = 145;
    static final int GLASS_COUNT = 247;
    static final int PIPE_COUNT = 77;
    static final int PORT_COUNT = 40;
    static final int MIN_PORT_CASINGS = 24;

    // Layers run from top to bottom; each row advances from front to back.
    // spotless:off
    static final String[][] SHAPE = {
        {
            "               ",
            "               ",
            "               ",
            "               ",
            "               ",
            "               ",
            "               ",
            "               ",
            "               ",
            "               ",
            "               ",
            "  FGF FGF FGF  ",
            "               ",
            "               ",
            "               "
        },
        {
            "               ",
            "               ",
            "               ",
            "               ",
            "               ",
            "               ",
            "               ",
            "               ",
            "               ",
            "               ",
            " CCCCCCCCCCCCC ",
            " CCCCCCCCCCCCC ",
            " CCCCCCCCCCCCC ",
            "               ",
            "               "
        },
        {
            "               ",
            "               ",
            "               ",
            "               ",
            "     CCCCC     ",
            "               ",
            "               ",
            "     CCCCC     ",
            "               ",
            "               ",
            " FGGGFGGGFGGGF ",
            " F F F   F F F ",
            " FGGGFGGGFGGGF ",
            "               ",
            "               "
        },
        {
            "               ",
            "               ",
            "               ",
            "  PPPPPPPPPPP  ",
            "     FGGGF     ",
            "     CGGGC     ",
            "               ",
            "     FGGGF     ",
            "     CGGGC     ",
            "               ",
            " CCCCCCCCCCCCC ",
            " CPPPPPPPPPPPC ",
            " CCCCCCCCCCCCC ",
            "               ",
            "               "
        },
        {
            "               ",
            " CCC C   C CCC ",
            " GFG       GFG ",
            " GPFFFFPFFFFPG ",
            " CCC FGGGF CCC ",
            " GFG G   G GFG ",
            " GFG CCCCC GFG ",
            " CCC FGGGF CCC ",
            " GFG G   G GFG ",
            " GFG CCCCC GFG ",
            " CCC C   C CCC ",
            " FPFFFFPFFFFPF ",
            " GFG       GFG ",
            " CCC C   C CCC ",
            "               "
        },
        {
            "               ",
            "CGGGCCCCCCCGGGC",
            "G   GF   FG   G",
            "G P GF P FG P G",
            "CF FCCCCCCCF FC",
            "G   GF   FG   G",
            "G   GF   FG   G",
            "CF FCCCCCCCF FC",
            "G   GF   FG   G",
            "G   GF   FG   G",
            "CF FCCCCCCCF FC",
            "G P GF P FG P G",
            "G   GF   FG   G",
            "CGGGCCCCCCCGGGC",
            "               "
        },
        {
            "               ",
            "CGPGCCGGGCCGPGC",
            "F P FG   GF P F",
            "F P FG P GF P F",
            "C P CC   CC P C",
            "F P FG   GF P F",
            "F P FG   GF P F",
            "C P CC   CC P C",
            "F P FG   GF P F",
            "F P FG   GF P F",
            "C P CC   CC P C",
            "F P FG P GF P F",
            "F P FG   GF P F",
            "CGPGCCGGGCCGPGC",
            "               "
        },
        {
            "               ",
            "CGGGCCGGGCCGGGC",
            "G   GG   GG   G",
            "G   GG P GG   G",
            "CF FCC   CCF FC",
            "G   GG   GG   G",
            "G   GG   GG   G",
            "CF FCC   CCF FC",
            "G   GG   GG   G",
            "G   GG   GG   G",
            "CF FCC   CCF FC",
            "G   GG P GG   G",
            "G   GG   GG   G",
            "CGGGCCGGGCCGGGC",
            "               "
        },
        {
            " CCCCCGGGCCCCC ",
            " CCC C P C CCC ",
            " CCC G P G CCC ",
            " CCC G P G CCC ",
            " CCC C P C CCC ",
            " CCC G P G CCC ",
            " CCC G P G CCC ",
            " CCC C P C CCC ",
            " CCC G P G CCC ",
            " CCC G P G CCC ",
            " CCC C P C CCC ",
            " CCC G P G CCC ",
            " CCC G P G CCC ",
            " CCC C P C CCC ",
            " CCCCCGGGCCCCC "
        },
        {
            " CHHHHH~HHHHHC ",
            " CCC C   C CCC ",
            "     G   G     ",
            "     G   G     ",
            " CCC FFFFF CCC ",
            "     G   G     ",
            "     G   G     ",
            " CCC FFFFF CCC ",
            "     G   G     ",
            "     G   G     ",
            " CCC FFFFF CCC ",
            "     G   G     ",
            "     G   G     ",
            " CCC C   C CCC ",
            " CHHHHHCHHHHHC "
        },
        {
            " CHHHHHCHHHHHC ",
            " CCC CCCCC CCC ",
            " C C C   C C C ",
            " C C C   C C C ",
            " CCC C   C CCC ",
            " C C C   C C C ",
            " C C C   C C C ",
            " CCC C   C CCC ",
            " C C C   C C C ",
            " C C C   C C C ",
            " CCC C   C CCC ",
            " C C C   C C C ",
            " C C C   C C C ",
            " CCC CCCCC CCC ",
            " CHHHHHCHHHHHC "
        }
    };
    // spotless:on

    private MegaLatexShape() {}
}
