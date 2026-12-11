#include <MsgBoxConstants.au3>

If $CmdLine[0] < 1 Then
    Exit 2
EndIf

Local $filePath = $CmdLine[1]
If Not WinWaitActive("[CLASS:#32770]", "", 15) Then
    Exit 3
EndIf

ControlSetText("[CLASS:#32770]", "", "Edit1", $filePath)
ControlClick("[CLASS:#32770]", "", "Button1")
Exit 0