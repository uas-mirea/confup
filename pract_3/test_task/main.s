#sec $00
    ; Наша замечательная учебная ВМ не имеет инструкция для перемещения PC
    ; (то есть JP, JR и им подобных), поэтому реализация такая
    lda $200
    lda
    slm $100
    ldm $300

    lda $204
    lda
    slm $100
    ldm $304

    lda $208
    lda
    slm $100
    ldm $308

    lda $20c
    lda
    slm $100
    ldm $30c

    lda $210
    lda
    slm $100
    ldm $310

    lda $214
    lda
    slm $100
    ldm $314

    lda $218
    lda
    slm $100
    ldm $318

    lda $21c
    lda
    slm $100
    ldm $31c

    lda $220
    lda
    slm $100
    ldm $320

    lda $224
    lda
    slm $100
    ldm $324

    ; Illegal instruction - единственный способ выйти. Ура
    .b $69

#sec $100
    .i 4

#sec $200
    .i 1
    .i 2
    .i 3
    .i 4
    .i 5
    .i 6
    .i 7
    .i 8
    .i 9
    .i 10