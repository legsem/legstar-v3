@import org.legstar.cobol.generator.model.RenderingModel
@import org.legstar.cobol.generator.model.RenderingZonedInteger
@param RenderingModel model
@param RenderingZonedInteger field

!{var fieldName = field.fieldName();}

    public Integer@if(field.isArray())[]@endif ${field.getterName()}() {
        return ${fieldName};
    }

    public void ${field.setterName()}(Integer@if(field.isArray())[]@endif ${fieldName}) {
        this.${fieldName} = ${fieldName};
    }