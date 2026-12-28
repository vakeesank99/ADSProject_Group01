// ADS I Class Project
// Pipelined RISC-V Core - EX Stage
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 01/09/2026 by Tobias Jauch (@tojauch)

/*
Instruction Execute (EX) Stage: ALU operations and exception detection

Instantiated Modules:
    ALU: Integrate your module from Assignment02 for arithmetic/logical operations

ALU Interface:
    alu.io.operandA: first operand input
    alu.io.operandB: second operand input
    alu.io.operation: operation code controlling ALU function
    alu.io.aluResult: computation result output

Internal Signals:
    Map uopc codes to ALUOp values

Functionality:
    Map instruction uop to ALU operation code
    Pass operands to ALU
    Output results to pipeline

Outputs:
    aluResult: computation result from ALU
    exception: pass exception flag
*/

package core_tile

import chisel3._
import chisel3.util._
import Assignment02.{ALU, ALUOp}
import uopc._

// -----------------------------------------
// Execute Stage
// -----------------------------------------
class EX extends Module {
  
  val io = IO(new Bundle {
    val UOP = Input(UInt(5.W))
    val RD = Input(UInt(5.W))
    val OperandA = Input(UInt(32.W))
    val OperandB = Input(UInt(32.W))
    val XcptInvalid = Input(Bool())
    
    val regDest = Output(UInt(5.W))
    val aluResult = Output(UInt(32.W))
    val exception = Output(Bool())
  })

    val ALUnit = Module(new ALU)
    
    // uop to ALU Operation
    when( (io.UOP === ADD) || (io.UOP === ADDI) ){
        ALUnit.io.operation := ALUOp.ADD
    }.elsewhen( (io.UOP === SUB)){
        ALUnit.io.operation := ALUOp.SUB
    }.elsewhen( (io.UOP === AND) || (io.UOP === ANDI) ){
        ALUnit.io.operation := ALUOp.AND
    }.elsewhen( (io.UOP === OR )|| (io.UOP === ORI) ){
        ALUnit.io.operation := ALUOp.OR
    }.elsewhen( (io.UOP === XOR) || (io.UOP === XORI) ){
        ALUnit.io.operation := ALUOp.XOR
    }.elsewhen( (io.UOP === SLL) || (io.UOP === SLLI) ){
        ALUnit.io.operation := ALUOp.SLL
    }.elsewhen( (io.UOP === SRL) || (io.UOP === SRLI) ){
        ALUnit.io.operation := ALUOp.SRL
    }.elsewhen( (io.UOP === SRA) || (io.UOP === SRAI) ){
        ALUnit.io.operation := ALUOp.SRA
    }.elsewhen( (io.UOP === SLT) || (io.UOP === SLTI) ){
        ALUnit.io.operation := ALUOp.SLT
    }.elsewhen( (io.UOP === SLTU) || (io.UOP === SLTIU) ){
        ALUnit.io.operation := ALUOp.SLTU
    }.otherwise{
        ALUnit.io.operation := ALUOp.INVALID
    }
    
    ALUnit.io.operandA := io.OperandA
    ALUnit.io.operandB := io.OperandB
    io.regDest := io.RD
    io.exception := io.XcptInvalid
    io.aluResult := ALUnit.io.aluResult
}