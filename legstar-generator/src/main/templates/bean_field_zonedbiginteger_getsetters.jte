@import org.legstar.cobol.generator.model.RenderingModel
@import org.legstar.cobol.generator.model.RenderingZonedBigInteger
@param RenderingModel model
@param RenderingZonedBigInteger field

!{var fieldName = field.fieldName();}

    public BigInteger@if(field.isArray())[]@endif ${field.getterName()}() {
        return ${fieldName};
    }

    public void ${field.setterName()}(BigInteger@if(field.isArray())[]@endif ${fieldName}) {
        this.${fieldName} = ${fieldName};
    }