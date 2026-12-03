// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package readserial

import chisel3._
import chiseltest._
import org.scalatest.flatspec.AnyFlatSpec


/** 
  *read serial tester
  */
class ReadSerialTester extends AnyFlatSpec with ChiselScalatestTester {

  "ReadSerial" should "work" in {
    test(new ReadSerial).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>

        /*dut.io.rxd.poke(...)
         *dut.clock.step(...)
         *dut.io.valid.expect(...)
         *dut.io.data.expect("b11111111".U) 
         *...
         *TODO: Add your testcases here
         */
        // 1) Normal Transmission Check
        dut.io.rxd.poke(1.U)
        dut.clock.step()
        dut.io.rxd.poke(1.U)
        dut.clock.step()
        
        // Send start bit (0)
        dut.io.rxd.poke(0.U)
        dut.clock.step()

        // Send data byte: 10110010 (MSB first)
        val data = "b10110010".U(8.W)

        for (i <- 0 until 8) {
          dut.io.rxd.poke(data(7 - i))
          dut.clock.step()
        }

        // Check received data
        dut.io.data.expect("b10110010".U)

        // 2) Back to Back Txn Check
        // Send Immediate start bit (0)
        dut.io.rxd.poke(0.U)
        dut.clock.step()

        // Send data byte: 10110010 (MSB first)
        val data_new = "b10100010".U(8.W)

        for (i <- 0 until 8) {
          dut.io.rxd.poke(data_new(7 - i))
          dut.clock.step()
        }
        // Check received data
        dut.io.data.expect("b10100010".U)

        // 3) Normal Transmission Check with Reset inbetween
        dut.io.rxd.poke(1.U)
        dut.clock.step()
        dut.io.rxd.poke(1.U)
        dut.clock.step()

        // Transmission
        // Send start bit (0)
        dut.io.rxd.poke(0.U)
        dut.clock.step()

        // Send data byte: 10110010 (MSB first)
        val data_new_new = "b10111010".U(8.W)

        for (i <- 0 until 4) {
          dut.io.rxd.poke(data_new_new(7 - i))
          dut.clock.step()
        }
        // Reset inbetween Txn
        dut.io.reset_n.poke(1.U)
        dut.clock.step()

        // Check received data
        dut.io.data.expect(0.U)

        }
    } 
}

