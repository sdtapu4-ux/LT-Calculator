package com.lt.calculator.core.engine

data class ScientificConstant(
    val symbol: String,
    val name: String,
    val value: Double,
    val formattedValue: String,
    val unit: String,
    val category: String
)

object ScientificConstantsLibrary {
    val constants = listOf(
        ScientificConstant("c", "Speed of Light in Vacuum", 299792458.0, "2.99792458×10⁸", "m/s", "Universal"),
        ScientificConstant("h", "Planck Constant", 6.62607015e-34, "6.62607015×10⁻³⁴", "J·s", "Quantum"),
        ScientificConstant("ħ", "Reduced Planck Constant", 1.054571817e-34, "1.05457182×10⁻³⁴", "J·s", "Quantum"),
        ScientificConstant("G", "Newtonian Gravitation", 6.67430e-11, "6.67430×10⁻¹¹", "m³/(kg·s²)", "Universal"),
        ScientificConstant("e", "Elementary Charge", 1.602176634e-19, "1.60217663×10⁻¹⁹", "C", "Electromagnetic"),
        ScientificConstant("mₑ", "Electron Mass", 9.1093837015e-31, "9.10938370×10⁻³¹", "kg", "Atomic"),
        ScientificConstant("mₚ", "Proton Mass", 1.67262192369e-27, "1.67262192×10⁻²⁷", "kg", "Atomic"),
        ScientificConstant("mₙ", "Neutron Mass", 1.67492749804e-27, "1.67492750×10⁻²⁷", "kg", "Atomic"),
        ScientificConstant("Nₐ", "Avogadro Constant", 6.02214076e23, "6.02214076×10²³", "mol⁻¹", "Chemical"),
        ScientificConstant("k", "Boltzmann Constant", 1.380649e-23, "1.380649×10⁻²³", "J/K", "Thermodynamic"),
        ScientificConstant("R", "Molar Gas Constant", 8.314462618, "8.31446262", "J/(mol·K)", "Thermodynamic"),
        ScientificConstant("ε₀", "Vacuum Permittivity", 8.8541878128e-12, "8.85418781×10⁻¹²", "F/m", "Electromagnetic"),
        ScientificConstant("μ₀", "Vacuum Permeability", 1.25663706212e-6, "1.25663706×10⁻⁶", "N/A²", "Electromagnetic"),
        ScientificConstant("F", "Faraday Constant", 96485.33212, "96485.33212", "C/mol", "Chemical"),
        ScientificConstant("σ", "Stefan-Boltzmann Constant", 5.670374419e-8, "5.67037442×10⁻⁸", "W/(m²·K⁴)", "Thermodynamic"),
        ScientificConstant("g", "Standard Gravity", 9.80665, "9.80665", "m/s²", "Universal"),
        ScientificConstant("atm", "Standard Atmosphere", 101325.0, "101325", "Pa", "Thermodynamic"),
        ScientificConstant("a₀", "Bohr Radius", 5.29177210903e-11, "5.29177211×10⁻¹¹", "m", "Atomic"),
        ScientificConstant("R∞", "Rydberg Constant", 10973731.56816, "1.09737316×10⁷", "m⁻¹", "Atomic"),
        ScientificConstant("α", "Fine-Structure Constant", 7.2973525693e-3, "7.29735257×10⁻³", "1", "Quantum"),
        ScientificConstant("φ", "Golden Ratio", 1.61803398875, "1.61803399", "1", "Mathematical")
    )
}

enum class UnitCategory(val label: String) {
    LENGTH("Length"),
    MASS("Mass"),
    TEMPERATURE("Temperature"),
    TIME("Time"),
    AREA("Area"),
    VOLUME("Volume"),
    SPEED("Speed"),
    PRESSURE("Pressure"),
    ENERGY("Energy"),
    DATA("Data")
}

data class ConversionUnit(
    val id: String,
    val symbol: String,
    val name: String,
    val toBaseFactor: Double
)

object UnitConverterEngine {
    val unitsByCategory: Map<UnitCategory, List<ConversionUnit>> = mapOf(
        UnitCategory.LENGTH to listOf(
            ConversionUnit("m", "m", "Meter", 1.0),
            ConversionUnit("km", "km", "Kilometer", 1000.0),
            ConversionUnit("cm", "cm", "Centimeter", 0.01),
            ConversionUnit("mm", "mm", "Millimeter", 0.001),
            ConversionUnit("um", "μm", "Micrometer", 1e-6),
            ConversionUnit("mi", "mi", "Mile", 1609.344),
            ConversionUnit("yd", "yd", "Yard", 0.9144),
            ConversionUnit("ft", "ft", "Foot", 0.3048),
            ConversionUnit("in", "in", "Inch", 0.0254),
            ConversionUnit("nmi", "nmi", "Nautical Mile", 1852.0)
        ),
        UnitCategory.MASS to listOf(
            ConversionUnit("kg", "kg", "Kilogram", 1.0),
            ConversionUnit("g", "g", "Gram", 0.001),
            ConversionUnit("mg", "mg", "Milligram", 1e-6),
            ConversionUnit("t", "t", "Metric Ton", 1000.0),
            ConversionUnit("lb", "lb", "Pound", 0.45359237),
            ConversionUnit("oz", "oz", "Ounce", 0.028349523125)
        ),
        UnitCategory.TEMPERATURE to listOf(
            ConversionUnit("C", "°C", "Celsius", 1.0),
            ConversionUnit("F", "°F", "Fahrenheit", 1.0),
            ConversionUnit("K", "K", "Kelvin", 1.0)
        ),
        UnitCategory.TIME to listOf(
            ConversionUnit("s", "s", "Second", 1.0),
            ConversionUnit("ms", "ms", "Millisecond", 0.001),
            ConversionUnit("min", "min", "Minute", 60.0),
            ConversionUnit("h", "h", "Hour", 3600.0),
            ConversionUnit("d", "d", "Day", 86400.0),
            ConversionUnit("wk", "wk", "Week", 604800.0)
        ),
        UnitCategory.AREA to listOf(
            ConversionUnit("m2", "m²", "Square Meter", 1.0),
            ConversionUnit("km2", "km²", "Square Kilometer", 1e6),
            ConversionUnit("cm2", "cm²", "Square Centimeter", 1e-4),
            ConversionUnit("ha", "ha", "Hectare", 10000.0),
            ConversionUnit("acre", "acre", "Acre", 4046.8564224),
            ConversionUnit("ft2", "ft²", "Square Foot", 0.09290304)
        ),
        UnitCategory.VOLUME to listOf(
            ConversionUnit("L", "L", "Liter", 1.0),
            ConversionUnit("mL", "mL", "Milliliter", 0.001),
            ConversionUnit("m3", "m³", "Cubic Meter", 1000.0),
            ConversionUnit("gal", "gal", "US Gallon", 3.785411784),
            ConversionUnit("floz", "fl oz", "Fluid Ounce", 0.02957352956)
        ),
        UnitCategory.SPEED to listOf(
            ConversionUnit("mps", "m/s", "Meters/sec", 1.0),
            ConversionUnit("kmh", "km/h", "Kilometers/hr", 1.0 / 3.6),
            ConversionUnit("mph", "mph", "Miles/hr", 0.44704),
            ConversionUnit("kn", "kn", "Knot", 0.514444444)
        ),
        UnitCategory.PRESSURE to listOf(
            ConversionUnit("Pa", "Pa", "Pascal", 1.0),
            ConversionUnit("kPa", "kPa", "Kilopascal", 1000.0),
            ConversionUnit("bar", "bar", "Bar", 100000.0),
            ConversionUnit("atm", "atm", "Atmosphere", 101325.0),
            ConversionUnit("psi", "psi", "PSI", 6894.757293)
        ),
        UnitCategory.ENERGY to listOf(
            ConversionUnit("J", "J", "Joule", 1.0),
            ConversionUnit("kJ", "kJ", "Kilojoule", 1000.0),
            ConversionUnit("cal", "cal", "Calorie", 4.184),
            ConversionUnit("kcal", "kcal", "Kilocalorie", 4184.0),
            ConversionUnit("Wh", "Wh", "Watt-hour", 3600.0),
            ConversionUnit("kWh", "kWh", "Kilowatt-hour", 3.6e6),
            ConversionUnit("eV", "eV", "Electronvolt", 1.602176634e-19)
        ),
        UnitCategory.DATA to listOf(
            ConversionUnit("B", "B", "Byte", 1.0),
            ConversionUnit("KB", "KB", "Kilobyte", 1024.0),
            ConversionUnit("MB", "MB", "Megabyte", 1048576.0),
            ConversionUnit("GB", "GB", "Gigabyte", 1073741824.0),
            ConversionUnit("TB", "TB", "Terabyte", 1099511627776.0),
            ConversionUnit("bit", "bit", "Bit", 0.125)
        )
    )

    fun convert(value: Double, category: UnitCategory, from: ConversionUnit, to: ConversionUnit): Double {
        if (category == UnitCategory.TEMPERATURE) {
            val celsius = when (from.id) {
                "C" -> value
                "F" -> (value - 32.0) * 5.0 / 9.0
                "K" -> value - 273.15
                else -> value
            }
            return when (to.id) {
                "C" -> celsius
                "F" -> celsius * 9.0 / 5.0 + 32.0
                "K" -> celsius + 273.15
                else -> celsius
            }
        }
        val base = value * from.toBaseFactor
        return base / to.toBaseFactor
    }
}
