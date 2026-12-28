// ADS I Class Project
// Pipelined RISC-V Core - ID Stage
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 01/09/2026 by Tobias Jauch (@tojauch)

/*
Instruction Decode (ID) Stage: decoding and operand fetch

Extracted Fields from 32-bit Instruction (see RISC-V specification for reference):
    opcode: instruction format identifier
    funct3: selects variant within instruction format
    funct7: further specifies operation type (R-type only)
    rd: destination register address
    rs1: first source register address
    rs2: second source register address
    imm: 12-bit immediate value (I-type, sign-extended)

Register File Interfaces:
    regFileReq_A, regFileResp_A: read port for rs1 operand
    regFileReq_B, regFileResp_B: read port for rs2 operand

Internal Signals:
    Combinational decoders for instructions

Functionality:
    Decode opcode to determine instruction and identify operation (ADD, SUB, XOR, ...)
    Output: uop (operation code), rd, operandA (from rs1), operandB (rs2 or immediate)

Outputs:
    uop: micro-operation code (identifies instruction type)
    rd: destination register index
    operandA: first operand
    operandB: second operand 
    XcptInvalid: exception flag for invalid instructions
*/

package core_tile

import chisel3._
import chisel3.util._
import uopc._

// -----------------------------------------
// Decode Stage
// -----------------------------------------

class ID extends Module {
  val io = IO(new Bundle {
    val instr = Input(UInt(32.W))
    // Reg Interface
    val regFileReq_A = Output(new regFileReadReq())
    val regFileResp_A = Input(new regFileReadResp())
    val regFileReq_B = Output(new regFileReadReq())
    val regFileResp_B = Input(new regFileReadResp()) 
    // Output
    val uop = Output(UInt(5.W))
    val rd = Output(UInt(5.W))
    val operandA = Output(UInt(32.W))
    val operandB = Output(UInt(32.W))
    val XcptInvalid = Output(Bool())
  })
    // common
    val opcode = io.instr(6, 0) // 7 bit
    val rd     = io.instr(11, 7) // 5 bit
    val funct3 = io.instr(14, 12) // 3 bit
    val rs1    = io.instr(19, 15) // 5 bit
    // I-Type
    val immediate = io.instr(31, 20) // 12 bit
    val shamt = io.instr(24, 20) // 5 bit
    // R-Type
    val rs2    = io.instr(24, 20) // 5 bit
    val funct7 = io.instr(31, 25) // 7 bit
    

    // Static assignment won't vary for different op
    io.regFileReq_A.addr := rs1
    io.rd := rd
    io.operandA := io.regFileResp_A.data    

    // Defaults for switch case
    io.uop := INVALID
    io.regFileReq_B.addr := rs2
    io.XcptInvalid := true.B
    io.operandB := io.regFileResp_B.data

    switch(opcode) {
        is("b0110011".U) 
        { // R - Type
            switch(Cat(funct7, funct3)) {
                // Arithmetic ADD
                is("b0000000000".U) {
                    io.uop := ADD
                    io.XcptInvalid := false.B
                }
                // Arithmetic SUB
                is("b0100000000".U) {
                    io.uop := SUB
                    io.XcptInvalid := false.B
                }
                // Logical AND
                is("b0000000111".U) {
                    io.uop := AND
                    io.XcptInvalid := false.B
                }
                // Logical OR
                is("b0000000110".U) {
                    io.uop := OR
                    io.XcptInvalid := false.B
                }
                // Logical XOR
                is("b0000000100".U) {
                    io.uop := XOR
                    io.XcptInvalid := false.B
                }
                // Shift SLL
                is("b0000000001".U) {
                    io.uop := SLL
                    io.XcptInvalid := false.B
                }
                // Shift SRL
                is("b0000000101".U) { // SRL
                    io.uop := SRL
                    io.XcptInvalid := false.B
                }
                // Shift SRA
                is("b0100000101".U) { // SRA
                    io.uop := SRA
                    io.XcptInvalid := false.B
                }
                // Set SLT
                is("b0000000010".U) {
                    io.uop := SLT
                    io.XcptInvalid := false.B
                }
                // Set SLTU
                is("b0000000011".U) {
                    io.uop := SLTU
                    io.XcptInvalid := false.B
                }
            }
        }

        is("b0010011".U) 
        { // I - Type
            io.operandB := immediate
            switch(funct3) {
                // Arithmetic ADDI
                is("b000".U) {
                    io.uop := ADDI
                    io.XcptInvalid := false.B
                }

                // Logical ANDI
                is("b111".U) {
                    io.uop := ANDI
                    io.XcptInvalid := false.B
                }

                // Logical ORI
                is("b110".U) {
                    io.uop := ORI
                    io.XcptInvalid := false.B
                }

                // Logical XORI
                is("b100".U) {
                    io.uop := XORI
                    io.XcptInvalid := false.B
                }

                // Shift SLLI
                is("b001".U) {
                    when(funct7 === "b0000000".U) {
                        io.operandB := shamt
                        io.uop := SLLI
                        io.XcptInvalid := false.B
                    }
                }

                // Shift SRLI / SRAI
                is("b101".U) {
                    when(funct7 === "b0000000".U ) {    // SRLI
                        io.operandB := shamt
                        io.uop := SRLI
                        io.XcptInvalid := false.B
                    }
                    .elsewhen(funct7 === "b0100000".U){  // SRAI
                        io.operandB := shamt
                        io.uop := SRAI
                        io.XcptInvalid := false.B
                    }
                }

                // Set SLTI
                is("b010".U) {
                    io.uop := SLTI
                    io.XcptInvalid := false.B
                }

                // Set SLTIU
                is("b011".U) {
                    io.uop := SLTIU
                    io.XcptInvalid := false.B
                }
            }
        }
    }
}



// R-Type
// Instruction	Opcode [6:0]	funct3 [14:12]	funct7 [31:25]
// ADD	        0110011	        000	            0000000
// SUB	        0110011	        000	            0100000
// AND	        0110011	        111	            0000000
// OR	        0110011	        110	            0000000
// XOR	        0110011	        100	            0000000
// SLL	        0110011	        001	            0000000
// SRL	        0110011	        101	            0000000
// SRA	        0110011	        101	            0100000
// SLT	        0110011	        010	            0000000
// SLTU	        0110011	        011	            0000000

// I-Type
// Instruction	Opcode [6:0]	funct3 [14:12]	Bits [31:25]
// ADDI	        0010011	        000	            Immediate
// ANDI	        0010011	        111	            Immediate
// ORI	        0010011	        110	            Immediate
// XORI	        0010011	        100	            Immediate
// SLLI	        0010011	        001	            0000000 special
// SRLI	        0010011	        101	            0000000 special
// SRAI	        0010011	        101	            0100000 special
// SLTI	        0010011	        010	            Immediate
// SLTIU	    0010011	        011	            Immediate
