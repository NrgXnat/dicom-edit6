// this anon script defines treatment of MR objects.

script_version := "mr-1.0"

echo format["Script version: {0}", script_version]
(0010,0010) := "mr"

if ( (0008,0060) = "MR") {
    if ( (0008,0070) = "SIEMENS") {
        include file:///resources/das/mr_siemens.das
    }
    elseif ( (0008,0070) = "GE") {
        include file:///resources/das/mr_ge.das
    }
    else {
        (0010,0020) := "unspecified MR"
    }
}
